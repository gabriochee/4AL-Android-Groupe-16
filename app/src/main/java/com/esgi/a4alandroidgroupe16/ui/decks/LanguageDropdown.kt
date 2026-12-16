package com.esgi.a4alandroidgroupe16.ui.decks

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.DeckLanguage
import com.esgi.a4alandroidgroupe16.data.findDeckLanguage

@Composable
internal fun languageLabel(value: String): String {
    if (value.isBlank()) return stringResource(R.string.choose_language)
    val language = findDeckLanguage(value) ?: return value
    return stringResource(language.label)
}

@Composable
internal fun LanguageDropdown(
    selectedLabel: String,
    languages: List<DeckLanguage>,
    onSelect: (DeckLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text(selectedLabel)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            for (language in languages) {
                DropdownMenuItem(
                    text = { Text(stringResource(language.label)) },
                    onClick = {
                        onSelect(language)
                        expanded = false
                    }
                )
            }
        }
    }
}
