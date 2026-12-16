package com.esgi.a4alandroidgroupe16.ui.decks

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.DeckLanguage
import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType
import com.esgi.a4alandroidgroupe16.ui.review.ReviewScreen
import com.esgi.a4alandroidgroupe16.ui.review.ReviewViewModel

private const val LIBRARY = "library"
private const val CREATE_DECK = "create-deck"
private const val DECK = "deck/{deckId}"
private const val EDIT_DECK = "deck/{deckId}/edit"
private const val NEW_CARD = "card-editor/{deckId}"
private const val EDIT_CARD = "deck/{deckId}/card/{cardId}"
private const val REVIEW = "review/{deckId}"
private val deckArgument = navArgument("deckId") { type = NavType.LongType }

@Composable
fun DecksApp(
    userId: Long,
    onClose: () -> Unit,
    model: DecksViewModel = viewModel(),
) {
    val nav = rememberNavController()
    Scaffold { padding ->
        NavHost(
            navController = nav,
            startDestination = LIBRARY,
            modifier = Modifier.padding(padding),
        ) {
            composable(LIBRARY) {
                val state by remember(userId) { model.observeDecks(userId) }
                    .collectAsState(initial = DeckLibraryState.Loading)
                var query by rememberSaveable { mutableStateOf("") }
                var selectedType by rememberSaveable { mutableStateOf("all") }
                Page(stringResource(R.string.deck_library_title)) {
                    Button(onClick = { nav.navigate(CREATE_DECK) }) {
                        Text(stringResource(R.string.deck_create))
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(stringResource(R.string.deck_search)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    androidx.compose.foundation.layout.Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DeckTypeFilter(selectedType == "all", R.string.deck_filter_all) { selectedType = "all" }
                        DeckTypeFilter(selectedType == "classic", R.string.deck_type_classic) { selectedType = "classic" }
                        DeckTypeFilter(selectedType == "language", R.string.deck_type_language) { selectedType = "language" }
                    }
                    when (val value = state) {
                        DeckLibraryState.Loading -> CircularProgressIndicator()
                        DeckLibraryState.Error -> Text(stringResource(R.string.deck_load_error))
                        is DeckLibraryState.Ready -> {
                            val decks = value.decks.filter { deck ->
                                val matchesType = when (selectedType) {
                                    "classic" -> deck.type == DeckType.CLASSIC
                                    "language" -> deck.type == DeckType.LANGUAGE
                                    else -> true
                                }
                                matchesType && deck.name.contains(query.trim(), ignoreCase = true)
                            }
                            if (decks.isEmpty()) {
                                Text(
                                    stringResource(
                                        if (value.decks.isEmpty()) {
                                            R.string.deck_empty_library
                                        } else {
                                            R.string.deck_no_match
                                        }
                                    )
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(decks, key = { it.id }) { deck ->
                                        DeckListItem(deck) { nav.navigate("deck/${deck.id}") }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(onClick = onClose) { Text(stringResource(R.string.back)) }
                }
            }
            composable(CREATE_DECK) {
                DeckFormScreen(
                    deck = null,
                    userId = userId,
                    model = model,
                    onSaved = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(EDIT_DECK, arguments = listOf(deckArgument)) { entry ->
                val deckId = requireNotNull(entry.arguments).getLong("deckId")
                val state by remember(deckId, userId) { model.observeDeck(deckId, userId) }
                    .collectAsState(initial = DeckDetailsState.Loading)
                when (val value = state) {
                    DeckDetailsState.Loading -> Page(stringResource(R.string.deck_edit)) {
                        CircularProgressIndicator()
                    }
                    DeckDetailsState.Error -> Page(stringResource(R.string.deck_edit)) {
                        Text(stringResource(R.string.deck_load_error))
                    }
                    is DeckDetailsState.Ready -> {
                        val deck = value.deck
                        if (deck == null) {
                            Page(stringResource(R.string.deck_edit)) {
                                Text(stringResource(R.string.deck_missing))
                            }
                        } else {
                            DeckFormScreen(
                                deck = deck,
                                userId = userId,
                                model = model,
                                onSaved = { nav.popBackStack() },
                                onBack = { nav.popBackStack() },
                            )
                        }
                    }
                }
            }
            composable(DECK, arguments = listOf(deckArgument)) { entry ->
                val deckId = requireNotNull(entry.arguments).getLong("deckId")
                val state by remember(deckId, userId) { model.observeDeck(deckId, userId) }
                    .collectAsState(initial = DeckDetailsState.Loading)
                val processing by model.processing.collectAsState()
                val operationError by model.operationError.collectAsState()
                when (val value = state) {
                    DeckDetailsState.Loading -> Page(stringResource(R.string.deck_details)) {
                        CircularProgressIndicator()
                    }
                    DeckDetailsState.Error -> Page(stringResource(R.string.deck_details)) {
                        Text(stringResource(R.string.deck_load_error))
                    }
                    is DeckDetailsState.Ready -> {
                        val deck = value.deck
                        if (deck == null) {
                            Page(stringResource(R.string.deck_details)) {
                                Text(stringResource(R.string.deck_missing))
                            }
                        } else {
                            DeckDetailsScreen(
                                deck = deck,
                                cards = value.cards,
                                processing = processing,
                                operationError = operationError,
                                onBack = { nav.popBackStack() },
                                onEditDeck = { nav.navigate("deck/$deckId/edit") },
                                onDeleteDeck = {
                                    model.deleteDeck(deckId, userId) {
                                        nav.navigate(LIBRARY) {
                                            popUpTo(LIBRARY) { inclusive = true }
                                        }
                                    }
                                },
                                onAddCard = { nav.navigate("card-editor/$deckId") },
                                onReview = { nav.navigate("review/$deckId") },
                                onEditCard = { cardId ->
                                    nav.navigate("deck/$deckId/card/$cardId")
                                },
                                onDeleteCard = { cardId ->
                                    model.deleteCard(cardId, userId) {}
                                },
                            )
                        }
                    }
                }
            }
            composable(NEW_CARD, arguments = listOf(deckArgument)) { entry ->
                val deckId = requireNotNull(entry.arguments).getLong("deckId")
                CardEditorRoute(
                    deckId = deckId,
                    userId = userId,
                    card = null,
                    model = model,
                    onSaved = { nav.popBackStack() },
                    onBack = { nav.popBackStack() },
                )
            }
            composable(
                EDIT_CARD,
                arguments = listOf(
                    deckArgument,
                    navArgument("cardId") { type = NavType.LongType },
                ),
            ) { entry ->
                val arguments = requireNotNull(entry.arguments)
                val deckId = arguments.getLong("deckId")
                val cardId = arguments.getLong("cardId")
                val state by remember(cardId, userId) { model.observeCard(cardId, userId) }
                    .collectAsState(initial = CardEditorState.Loading)
                when (val value = state) {
                    CardEditorState.Loading -> Page(stringResource(R.string.card_editor)) {
                        CircularProgressIndicator()
                    }
                    CardEditorState.Error -> Page(stringResource(R.string.card_editor)) {
                        Text(stringResource(R.string.deck_load_error))
                    }
                    is CardEditorState.Ready -> {
                        val card = value.card
                        if (card == null || card.card.deckId != deckId) {
                            Page(stringResource(R.string.card_editor)) {
                                Text(stringResource(R.string.card_missing))
                            }
                        } else {
                            CardEditorRoute(
                                deckId = deckId,
                                userId = userId,
                                card = card,
                                model = model,
                                onSaved = { nav.popBackStack() },
                                onBack = { nav.popBackStack() },
                            )
                        }
                    }
                }
            }
            composable(REVIEW, arguments = listOf(deckArgument)) { entry ->
                val deckId = requireNotNull(entry.arguments).getLong("deckId")
                val reviewViewModel: ReviewViewModel = viewModel()
                BackHandler(enabled = reviewViewModel.isSaving) { }
                ReviewScreen(
                    userId = userId,
                    reviewViewModel = reviewViewModel,
                    onStart = { reviewViewModel.startSession(userId, deckId) },
                    onFinish = { nav.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun CardEditorRoute(
    deckId: Long,
    userId: Long,
    card: CardWithMedia?,
    model: DecksViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val processing by model.processing.collectAsState()
    val operationError by model.operationError.collectAsState()
    CardEditorScreen(
        deckId = deckId,
        card = card?.card,
        media = card?.media.orEmpty(),
        processing = processing,
        operationError = operationError,
        onSave = { existing, cardDeckId, front, back, media ->
            model.saveCard(userId, existing, cardDeckId, front, back, media, onSaved)
        },
        onBack = onBack,
    )
}

@Composable
private fun DeckTypeFilter(selected: Boolean, label: Int, onSelect: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onSelect,
        label = { Text(stringResource(label)) },
        border = null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
private fun DeckListItem(deck: DeckEntity, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(deck.name, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(
                    if (deck.type == DeckType.CLASSIC) R.string.deck_type_classic else R.string.deck_type_language
                )
            )
            if (deck.type == DeckType.LANGUAGE && !deck.targetLanguage.isNullOrBlank()) {
                Text(stringResource(R.string.deck_target_language, languageLabel(deck.targetLanguage)))
            }
        }
    }
}

@Composable
private fun DeckFormScreen(
    deck: DeckEntity?,
    userId: Long,
    model: DecksViewModel,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    var name by rememberSaveable(deck?.id) { mutableStateOf(deck?.name.orEmpty()) }
    var language by rememberSaveable(deck?.id) { mutableStateOf(deck?.targetLanguage.orEmpty()) }
    var type by rememberSaveable(deck?.id) { mutableStateOf(deck?.type ?: DeckType.CLASSIC) }
    val processing by model.processing.collectAsState()
    val operationError by model.operationError.collectAsState()
    Page(stringResource(if (deck == null) R.string.deck_create else R.string.deck_edit)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(stringResource(R.string.deck_name)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text(stringResource(R.string.deck_type))
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DeckTypeFilter(type == DeckType.CLASSIC, R.string.deck_type_classic) { type = DeckType.CLASSIC }
            DeckTypeFilter(type == DeckType.LANGUAGE, R.string.deck_type_language) { type = DeckType.LANGUAGE }
        }
        if (type == DeckType.LANGUAGE) {
            Text(stringResource(R.string.deck_target_language_label))
            LanguageDropdown(languageLabel(language), DeckLanguage.entries) { selected ->
                language = selected.code
            }
        }
        if (operationError) {
            Text(
                stringResource(R.string.deck_operation_error),
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            enabled = name.isNotBlank() &&
                (type == DeckType.CLASSIC || language.isNotBlank()) &&
                !processing,
            onClick = {
                model.saveDeck(
                    userId = userId,
                    deckId = deck?.id,
                    name = name,
                    type = type,
                    language = language,
                    createdAt = deck?.createdAt,
                    onSaved = onSaved,
                )
            },
        ) {
            Text(stringResource(R.string.save))
        }
        TextButton(enabled = !processing, onClick = onBack) {
            Text(stringResource(R.string.back))
        }
    }
}

@Composable
private fun Page(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        content()
    }
}
