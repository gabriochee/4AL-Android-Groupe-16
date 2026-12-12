package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.DictionaryDao
import com.esgi.a4alandroidgroupe16.data.local.DictionaryEntry
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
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

        if (cached != null) return cached

        val definition = fetch(language, key) ?: return null
        val entry = DictionaryEntry(language.code, key, definition)

        dao.save(entry)

        return entry
    }
}

private suspend fun fetchDefinition(language: DeckLanguage, word: String): String? = withContext(Dispatchers.IO) {
    val encodedWord = URLEncoder.encode(word, "UTF-8")
    val url = URL(language.dictionaryUrl.replace("{word}", encodedWord))
    val connection = url.openConnection() as HttpURLConnection

    try {
        // Délai d'expiration de la requête
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.setRequestProperty("Accept", "application/json")

        when (val status = connection.responseCode) {

            HttpURLConnection.HTTP_OK -> connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val json = reader.readText()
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

    for (i in 0 until entries.length()) {
        val entry = entries.getJSONObject(i)
        val meanings = entry.getJSONArray("meanings")

        for (j in 0 until meanings.length()) {
            val definitions = meanings.getJSONObject(j).getJSONArray("definitions")

            for (k in 0 until definitions.length()) {
                val definition = definitions.getJSONObject(k).getString("definition").trim()

                if (definition.isNotEmpty()) {
                    return definition
                }
            }
        }
    }
    return null
}

internal fun readWiktApi(json: String): String? {
    val entries = JSONObject(json).getJSONArray("entries")
    for (i in 0 until entries.length()) {
        val senses = entries.getJSONObject(i).optJSONArray("senses") ?: continue
        for (j in 0 until senses.length()) {
            val glosses = senses.getJSONObject(j).optJSONArray("glosses") ?: continue
            for (k in 0 until glosses.length()) {
                val definition = glosses.getString(k).trim()
                if (definition.isNotEmpty()) return definition
            }
        }
    }
    return null
}
