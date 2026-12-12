package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.R

internal enum class DeckLanguage(
    val code: String,
    val label: Int,
    val dictionaryUrl: String,
    // Fonction pour renvoyer la définition étant donné que chaque API à son format
    val readDefinition: (String) -> String?
) {
    English("en", R.string.language_english,
        "https://api.dictionaryapi.dev/api/v2/entries/en/{word}", ::readFreeDictionary),
    French("fr", R.string.language_french,
        "https://api.wiktapi.dev/v1/fr/word/{word}?lang=fr", ::readWiktApi)
}
