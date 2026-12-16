package com.esgi.a4alandroidgroupe16.ui.decks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.textReviewDeck
import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType

@Composable
internal fun DeckDetailsScreen(
    deck: DeckEntity,
    cards: List<CardWithMedia>,
    processing: Boolean,
    operationError: Boolean,
    onBack: () -> Unit,
    onEditDeck: () -> Unit,
    onDeleteDeck: () -> Unit,
    onAddCard: () -> Unit,
    onReview: () -> Unit,
    onEditCard: (Long) -> Unit,
    onDeleteCard: (Long) -> Unit,
) {
    var confirmDelete by rememberSaveable(deck.id) { mutableStateOf(false) }
    var cardIdToDelete by rememberSaveable(deck.id) { mutableStateOf<Long?>(null) }
    val reviewDeck = remember(deck, cards) { textReviewDeck(deck, cards) }
    val dueCards = reviewDeck.dueCount(System.currentTimeMillis())

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(deck.name, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            stringResource(
                                if (deck.type == DeckType.CLASSIC) {
                                    R.string.deck_type_classic
                                } else {
                                    R.string.deck_type_language
                                }
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    TextButton(onClick = onEditDeck) {
                        Text(stringResource(R.string.deck_edit))
                    }
                }
            }
            if (deck.type == DeckType.LANGUAGE) {
                item {
                    Text(
                        stringResource(R.string.deck_target_language, languageLabel(deck.targetLanguage.orEmpty())),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryTile(Modifier.weight(1f), cards.size, R.string.deck_card_total)
                    SummaryTile(Modifier.weight(1f), reviewDeck.newCount, R.string.deck_new_count)
                    SummaryTile(Modifier.weight(1f), dueCards, R.string.deck_due_count)
                }
            }
            if (reviewDeck.cards.size < cards.size) {
                item { Text(stringResource(R.string.review_text_only)) }
            }
            item {
                Text(stringResource(R.string.deck_cards_heading), style = MaterialTheme.typography.titleLarge)
            }
            if (cards.isEmpty()) {
                item { Text(stringResource(R.string.deck_no_cards)) }
            } else {
                items(cards, key = { it.card.id }) { card ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CardPreview(
                            card = card,
                            modifier = Modifier.weight(1f),
                            onClick = { onEditCard(card.card.id) },
                        )
                        TextButton(
                            enabled = !processing,
                            onClick = { cardIdToDelete = card.card.id },
                        ) {
                            Text(stringResource(R.string.card_delete))
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                enabled = reviewDeck.cards.isNotEmpty() && !processing,
                onClick = onReview,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.start_review))
            }
            OutlinedButton(onClick = onAddCard, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.card_new))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(
                enabled = !processing,
                onClick = { confirmDelete = true },
            ) {
                Text(
                    stringResource(R.string.deck_delete),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { if (!processing) confirmDelete = false },
            title = { Text(stringResource(R.string.deck_delete_confirm_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.deck_delete_confirm_message))
                    if (operationError) {
                        Text(
                            stringResource(R.string.deck_operation_error),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = !processing, onClick = onDeleteDeck) {
                    Text(stringResource(R.string.deck_delete))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !processing,
                    onClick = { confirmDelete = false },
                ) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    val selectedCard = cards.firstOrNull { it.card.id == cardIdToDelete }
    if (selectedCard != null) {
        AlertDialog(
            onDismissRequest = { if (!processing) cardIdToDelete = null },
            title = { Text(stringResource(R.string.card_delete_confirm_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.card_delete_confirm_message))
                    if (operationError) {
                        Text(
                            stringResource(R.string.card_delete_error),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !processing,
                    onClick = { onDeleteCard(selectedCard.card.id) },
                ) {
                    Text(stringResource(R.string.card_delete))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !processing,
                    onClick = { cardIdToDelete = null },
                ) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun SummaryTile(modifier: Modifier, value: Int, label: Int) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(value.toString(), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun CardPreview(
    card: CardWithMedia,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(stringResource(R.string.card_front_label), style = MaterialTheme.typography.labelLarge)
            Text(
                card.card.frontText.ifBlank { stringResource(R.string.card_untitled) },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(stringResource(R.string.card_back_label), style = MaterialTheme.typography.labelLarge)
            Text(
                card.card.backText.ifBlank { stringResource(R.string.card_empty_side) },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (card.media.isNotEmpty()) {
                Text(stringResource(R.string.card_media_count, card.media.size))
            }
        }
    }
}
