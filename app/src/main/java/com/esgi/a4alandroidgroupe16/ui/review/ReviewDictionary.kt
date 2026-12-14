package com.esgi.a4alandroidgroupe16.ui.review

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R

// Regex qui fonctionne en Unicode pour tous les alphabets
private val wordPart = """\p{L}[\p{L}\p{M}]*"""
internal val dictionaryWords = Regex("$wordPart(?:['’-]$wordPart)*")

@Composable
internal fun DictionaryCardText(sentence: String, onWordClick: (String) -> Unit) {
    val links = TextLinkStyles(SpanStyle(textDecoration = TextDecoration.Underline))

    // String avec des portions de textes stylisées comme on le souhaite
    val text = buildAnnotatedString {
        // La phrase propre (sans lien cliquable)
        append(sentence)

        // Constructeur de liens qui ajoute les liens à posteriori selon la position dans le texte
        for (match in dictionaryWords.findAll(sentence)) {
            val link = LinkAnnotation.Clickable(match.value, links) { onWordClick(match.value) }
            addLink(link, match.range.first, match.range.last + 1)
        }
    }

   return Text(text, style = MaterialTheme.typography.headlineSmall)
}

// à mettre car ModalBottomSheet est experimental et Kotlin râle
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DefinitionSheet(state: DefinitionUiState, onDismiss: () -> Unit, onRetry: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(state.word, style = MaterialTheme.typography.headlineSmall)

            when {
                state.entry != null -> {
                    Column(
                        Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // On découpe le texte à chaque ligne vide pour retrouver les groupes.
                        for (group in state.entry.definition.split("\n\n")) {
                            // La première ligne contient la catégorie grammaticale.
                            val category = group.substringBefore('\n')
                            if (category.isNotEmpty()) {
                                Text(category, style = MaterialTheme.typography.titleMedium)
                            }
                            // Tout ce qui suit le premier saut de ligne forme la liste numérotée.
                            Text(group.substringAfter('\n'))
                        }
                    }
                }

                state.errorMessageRes != null -> {
                    Text(stringResource(state.errorMessageRes))
                    if (state.errorMessageRes == R.string.dictionary_unavailable) {
                        TextButton(onClick = onRetry) { Text(stringResource(R.string.retry_review)) }
                    }
                }

                else -> Text(stringResource(R.string.dictionary_loading))
            }
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close_review)) }
        }
    }
}
