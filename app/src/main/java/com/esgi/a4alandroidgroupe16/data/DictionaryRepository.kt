package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.DictionaryDao
import com.esgi.a4alandroidgroupe16.data.local.DictionaryEntry
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal class DictionaryRepository(
    private val dao: DictionaryDao,
    private val fetch: suspend (DeckLanguage, String) -> String? = ::fetchDefinition
) {
    suspend fun lookup(language: DeckLanguage, word: String): DictionaryEntry? {
        val key = word.lowercase()
        val cached = dao.find(language.code, key)

        // On réutilise le texte en cache s'il contient déjà une liste numérotée.
        if (cached != null && cached.definition.contains("\n1. ")) return cached

        // Si la recherche ne donne aucune définition, on quitte lookup sans rien enregistrer.
        val definition = fetch(language, key) ?: return null
        val entry = DictionaryEntry(language.code, key, definition)

        dao.save(entry)

        return entry
    }
}

private suspend fun fetchDefinition(language: DeckLanguage, word: String): String? = withContext(Dispatchers.IO) {
    // On encode le mot pour que l'URL accepte les accents et les espaces.
    val encodedWord = URLEncoder.encode(word, "UTF-8")
    val url = URL(language.dictionaryUrl.replace("{word}", encodedWord))
    val connection = url.openConnection() as HttpURLConnection

    try {
        // Délai d'expiration de la requête
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.setRequestProperty("Accept", "application/json")

        when (val status = connection.responseCode) {

            // En cas de succès, on lit la réponse en UTF-8. use ferme le lecteur à la fin du bloc.
            HttpURLConnection.HTTP_OK -> connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val json = reader.readText()
                // DeckLanguage choisit readFreeDictionary pour l'anglais et readWiktApi pour le français.
                language.readDefinition(json)
            }

            HttpURLConnection.HTTP_NOT_FOUND -> null

            else -> throw IOException("Dictionary HTTP $status")
        }
    } finally {
        connection.disconnect()
    }
}

internal fun readFreeDictionary(json: String): String? {
    val entries = JSONArray(json)
    // Chaque clef est une catégorie grammaticale
    val groups = mutableMapOf<String, MutableSet<String>>()

    for (i in 0 until entries.length()) {
        // Quand il n'y a pas de définition, on passe
        val meanings = entries.getJSONObject(i).optJSONArray("meanings") ?: continue

        // Chaque "meaning" est une catégorie grammaticale
        for (j in 0 until meanings.length()) {
            val meaning = meanings.getJSONObject(j)
            // "partOfSpeech" contient le nom de la catégorie
            val category = meaning.optString("partOfSpeech").trim()
            val definitions = meaning.optJSONArray("definitions") ?: continue
            val group = groups.getOrPut(category) { mutableSetOf() }

            for (k in 0 until definitions.length()) {
                val sense = definitions.getJSONObject(k)

                if (sense.isNull("definition")) continue

                val definition = sense.getString("definition").trim()

                if (definition.isNotEmpty()) group.add(definition)
            }
        }
    }
    return formatDefinitions(groups)
}

internal fun readWiktApi(json: String): String? {
    val entries = JSONObject(json).getJSONArray("definitions")
    val groups = mutableMapOf<String, MutableSet<String>>()

    for (i in 0 until entries.length()) {
        val entry = entries.getJSONObject(i)
        // "pos" = catégorie de l'entrée
        // "senses" = les différents sens du mot
        val category = entry.optString("pos").trim()
        val senses = entry.optJSONArray("senses") ?: continue
        val group = groups.getOrPut(category) { mutableSetOf() }

        for (j in 0 until senses.length()) {
            // Un sens peut avoir plusieurs définitions dans "glosses"
            val glosses = senses.getJSONObject(j).optJSONArray("glosses") ?: continue
            for (k in 0 until glosses.length()) {
                if (glosses.isNull(k)) continue
                val definition = glosses.getString(k).trim()
                if (definition.isNotEmpty()) group.add(definition)
            }
        }
    }
    return formatDefinitions(groups)
}

private fun formatDefinitions(groups: Map<String, Set<String>>): String? {
    val sections = mutableListOf<String>()

    for ((category, definitions) in groups) {
        if (definitions.isEmpty()) continue

        val lines = mutableListOf<String>()
        lines.add(category)

        var number = 1
        for (definition in definitions) {
            // On remplace les retours à la ligne de l'API pour garder une définition par ligne
            val cleanDefinition = definition.replace('\n', ' ')
            lines.add("$number. $cleanDefinition")
            number++
        }

        sections.add(lines.joinToString("\n"))
    }

    // le ViewModel affiche qu'aucune définition n'a été trouvée
    if (sections.isEmpty()) return null

    // On sépare les catégories avec 2 retours à la ligne
    return sections.joinToString("\n\n")
}
