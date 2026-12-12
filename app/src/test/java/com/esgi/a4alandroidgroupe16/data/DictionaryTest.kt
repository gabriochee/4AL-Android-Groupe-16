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
    fun wordsExcludePunctuationAndKeepContractions() {
        val words = dictionaryWords.findAll("Don't re-read «école, hâte?»").map { it.value }.toList()
        assertEquals(listOf("Don't", "re-read", "école", "hâte"), words)
    }

    @Test
    fun aSecondLookupUsesTheCacheRegardlessOfCase() = runBlocking {
        var calls = 0

        val repository = DictionaryRepository(dao) { language, key ->
            calls++
            "${language.code}: $key"
        }
        val first = repository.lookup(DeckLanguage.French, "École")
        val second = repository.lookup(DeckLanguage.French, "école")

        assertEquals("école", first?.word)
        assertEquals(first, second)
        assertEquals(1, calls)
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
