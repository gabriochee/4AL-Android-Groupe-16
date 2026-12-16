package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.R

internal enum class DeckLanguage(
    val code: String,
    val label: Int,
    val dictionaryUrl: String,
    // Chaque langue fournit une fonction qui transforme le JSON en texte ou renvoie null.
    val readDefinition: (String) -> String?
) {
    // Les deux-points de ::readFreeDictionary permettent de passer la fonction sans l'appeler.
    English("en", R.string.language_english,
        "https://api.dictionaryapi.dev/api/v2/entries/en/{word}", ::readFreeDictionary),
    French("fr", R.string.language_french,
        "https://api.wiktapi.dev/v1/fr/word/{word}/definitions?lang=fr", ::readWiktApi)
}

internal fun findDeckLanguage(code: String?): DeckLanguage? {
    for (language in DeckLanguage.entries) {
        if (language.code.equals(code, ignoreCase = true)) return language
    }
    return null
}
