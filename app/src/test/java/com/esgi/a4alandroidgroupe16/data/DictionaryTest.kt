package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.DictionaryDao
import com.esgi.a4alandroidgroupe16.data.local.DictionaryEntry
import com.esgi.a4alandroidgroupe16.ui.review.dictionaryWords
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DictionaryTest {
    private class FakeDictionaryDao : DictionaryDao {
        val cache = mutableMapOf<Pair<String, String>, DictionaryEntry>()

        override suspend fun find(language: String, word: String): DictionaryEntry? {
            val key = Pair(language, word)
            return cache[key]
        }

        override suspend fun save(entry: DictionaryEntry) {
            val key = Pair(entry.language, entry.word)
            cache[key] = entry
        }
    }

    private val dao = FakeDictionaryDao()

    @Test
    fun englishDefinitionsAreGroupedAndNumberedWithoutDuplicates() {
        val response = """
            [{"meanings":[
                {"partOfSpeech":"Adverb","definitions":[{"definition":"In this direction."}]},
                {"partOfSpeech":"preposition","definitions":[{"definition":"Towards."}]}
            ]},{"meanings":[
                {"partOfSpeech":"preposition","definitions":[{"definition":"Towards."},{"definition":"For."}]}
            ]}]
        """
        val expected = "Adverb\n1. In this direction.\n\npreposition\n1. Towards.\n2. For."
        assertEquals(expected, readFreeDictionary(response))
    }

    @Test
    fun frenchDefinitionsAreGroupedAcrossEntries() {
        val response = """
            {"definitions":[
                {"pos":"noun","senses":[{"glosses":["Ouverture.","Accès."]}]},
                {"pos":"verb","senses":[{"glosses":["Forme de porter."]}]},
                {"pos":"noun","senses":[{"glosses":["Entrée."]}]}
            ]}
        """
        val expected = "noun\n1. Ouverture.\n2. Accès.\n3. Entrée.\n\nverb\n1. Forme de porter."
        assertEquals(expected, readWiktApi(response))
    }

    @Test
    fun emptyDefinitionsAreIgnored() {
        assertNull(readFreeDictionary("""[{"meanings":[{"definitions":[{"definition":null}]}]}]"""))
        assertNull(readWiktApi("""{"definitions":[{"pos":"adj","senses":[{"glosses":[" "]}]}]}"""))
    }

    @Test
    fun wordsExcludePunctuationAndKeepContractions() {
        val words = dictionaryWords.findAll("Don't re-read «école, hâte?»").map { it.value }.toList()
        assertEquals(listOf("Don't", "re-read", "école", "hâte"), words)
    }

    @Test
    fun aSecondLookupUsesTheCacheRegardlessOfCase() = runBlocking {
        dao.save(DictionaryEntry("fr", "école", "Ancienne définition"))
        var calls = 0

        val repository = DictionaryRepository(dao) { _, _ ->
            calls++
            "noun\n1. Lieu d’étude."
        }
        val first = repository.lookup(DeckLanguage.French, "École")
        val second = repository.lookup(DeckLanguage.French, "école")

        assertEquals("école", first?.word)
        assertEquals("noun\n1. Lieu d’étude.", first?.definition)
        assertEquals(first, second)
        assertEquals(1, calls)
    }

    @Test
    fun sameWordHasSeparateDefinitionsInEachLanguage() = runBlocking {
        val english = "noun\n1. Informal conversation."
        val french = "noun\n1. Félin domestique."
        var calls = 0
        val repository = DictionaryRepository(dao) { language, _ ->
            calls++
            if (language == DeckLanguage.English) english else french
        }

        assertEquals(english, repository.lookup(DeckLanguage.English, "chat")?.definition)
        assertEquals(french, repository.lookup(DeckLanguage.French, "chat")?.definition)
        assertEquals(english, repository.lookup(DeckLanguage.English, "chat")?.definition)
        assertEquals(2, calls)
    }

    @Test
    fun aMissingWordAndANetworkErrorCanBeRetried() = runBlocking {
        // API qui ne trouve pas la définition
        val missing = DictionaryRepository(dao) { _, _ -> null }
        assertNull(missing.lookup(DeckLanguage.English, "hand"))

        // Simuler une erreur réseau
        val disconnected = DictionaryRepository(dao) { _, _ -> throw IOException() }
        try {
            disconnected.lookup(DeckLanguage.English, "hand")
            fail("Expected a network error")
        } catch (_: IOException) {
            // Vérifier que rien n'est mis en cache lors d'une erreur réseau
            assertTrue(dao.cache.isEmpty())
        }

        // Connexion rétablie
        val available = DictionaryRepository(dao) { _, _ -> "A part of the body." }
        assertEquals("hand", available.lookup(DeckLanguage.English, "hand")?.word)
    }
}
