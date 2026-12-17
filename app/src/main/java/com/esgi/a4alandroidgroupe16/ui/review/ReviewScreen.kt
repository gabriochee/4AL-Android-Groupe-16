package com.esgi.a4alandroidgroupe16.ui.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.dictionaryLanguage
import com.esgi.a4alandroidgroupe16.data.local.CardSide
import com.esgi.a4alandroidgroupe16.ui.cards.CardFaceContent
import com.esgi.a4alandroidgroupe16.ui.summary.SessionSummaryScreen

@Composable
internal fun ReviewScreen(
    userId: Long,
    reviewViewModel: ReviewViewModel,
    onStart: () -> Unit,
    onFinish: () -> Unit
) {
    val upcomingCards = reviewViewModel.upcomingCards
    val error = reviewViewModel.loadErrorRes
    val cardIndex = reviewViewModel.cardIndex
    val sessionCards = reviewViewModel.sessionCards

    LaunchedEffect(userId) {
        if (upcomingCards == null && error == null) onStart()
    }

    if (error != null) {
        Column(Modifier.padding(22.dp)) {
            Text(stringResource(error))
            Button(onClick = onStart) { Text(stringResource(R.string.retry_review)) }
            TextButton(onClick = onFinish) { Text(stringResource(R.string.close_review)) }
        }
        return
    }

    if (upcomingCards == null || reviewViewModel.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    if (cardIndex >= sessionCards.size) {
        SessionSummaryScreen(
            summary = reviewViewModel.summary,
            isDailyReview = reviewViewModel.isDailyReview,
            upcomingCards = upcomingCards,
            dueDate = reviewViewModel::dueDate,
            onFinish = onFinish,
            modifier = Modifier.padding(22.dp)
        )
        return
    }

    val showBack = reviewViewModel.showBack
    var drag by remember(cardIndex) { mutableStateOf(Offset.Zero) }
    var dragging by remember(cardIndex) { mutableStateOf(false) }
    val card = sessionCards[cardIndex]
    val language = dictionaryLanguage(card.deck)

    // Sans clipToBounds, la carte se dessine au dessus de la barre des taches
    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = card.deck.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineMedium
            )

            Text(stringResource(R.string.review_progress, cardIndex + 1, sessionCards.size))

            val swipe = if (reviewViewModel.isSaving) Modifier else Modifier.pointerInput(cardIndex, showBack) {
                val threshold = 40.dp.toPx()

                detectDragGestures(
                    // On peut swiper la carte que si elle est retournee
                    onDragStart = { dragging = showBack },
                    onDrag = { change, distance ->
                        // Cela évite que l'évenement ne soit remonter et intercepte par le listener d'appui
                        // par exmple
                        change.consume()
                        if (showBack) drag += distance
                    },
                    onDragCancel = {
                        drag = Offset.Zero
                        dragging = false
                    },
                    onDragEnd = {
                        val rating = diagonalRating(drag, threshold)

                        drag = Offset.Zero
                        dragging = false

                        if (showBack && rating != null) {
                            reviewViewModel.saveRating(userId, cardIndex, rating)
                        }
                    }
                )
            }
            Card(
                onClick = reviewViewModel::flipCard,
                enabled = !reviewViewModel.isSaving,
                modifier = Modifier.fillMaxWidth().weight(1f)
                    .then(swipe)
                    // Dessiner la carte qui bouge à la meme position que le doigt
                    .graphicsLayer {
                        translationX = drag.x
                        translationY = drag.y
                    },
                shape = RoundedCornerShape(25.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                ) {
                    val side = if (showBack) {
                        stringResource(R.string.card_back_label)
                    } else if (language != null) {
                        stringResource(R.string.review_front, stringResource(language.label))
                    } else {
                        stringResource(R.string.card_front_label)
                    }
                    Text(side, style = MaterialTheme.typography.labelLarge)

                    val cardSide = if (showBack) CardSide.BACK else CardSide.FRONT
                    val mediaForSide = card.media.filter { it.side == cardSide }
                    if (language != null && !showBack) {
                        val dictionary: DictionaryViewModel = viewModel()
                        val definition = dictionary.definition
                        if (definition != null) {
                            DefinitionSheet(
                                definition,
                                onDismiss = dictionary::close,
                                onRetry = { dictionary.open(language, definition.word) }
                            )
                        }
                        CardFaceContent(
                            text = card.front,
                            media = mediaForSide,
                            textStyle = MaterialTheme.typography.headlineSmall,
                            textContent = { text ->
                                DictionaryCardText(text) { word -> dictionary.open(language, word) }
                            },
                        )
                    } else {
                        CardFaceContent(
                            text = if (showBack) card.back else card.front,
                            media = mediaForSide,
                            textStyle = MaterialTheme.typography.headlineSmall,
                        )
                    }
                }
            }
            val hint = when {

                reviewViewModel.isSaving -> R.string.review_saving

                showBack -> R.string.review_swipe_hint

                language == null -> R.string.review_text_flip_hint

                else -> R.string.review_flip_hint
            }

            Text(
                text = stringResource(hint),
                modifier = Modifier.alpha(if (dragging) 0f else 1f)
            )

            if (reviewViewModel.saveFailed) {
                Text(stringResource(R.string.review_save_failed), color = MaterialTheme.colorScheme.error)
            }
        }
        if (dragging) {
            val selected = diagonalRating(drag, 1f)

            for (rating in ReviewRating.entries) {
                val active = rating == selected
                val color = colorResource(rating.haloColor)

                Canvas(modifier = Modifier.align(rating.corner).size(235.dp)) {

                    val corner = when (rating) {
                        ReviewRating.Again -> Offset.Zero
                        ReviewRating.Hard -> Offset(size.width, 0f)
                        ReviewRating.Good -> Offset(0f, size.height)
                        ReviewRating.Easy -> Offset(size.width, size.height)
                    }

                    drawRect(
                        brush = Brush.radialGradient(
                            // radialGradient nécessite 3 points pour définir l'opacité
                            // premier point = le centre, deuxième point = la moitié du rayon
                            // troisième point = le bord
                            0f to color.copy(alpha = 1f),
                            0.5f to color.copy(alpha = 0.5f),
                            1f to color.copy(alpha = 0f),
                            center = corner,
                            radius = size.minDimension
                        ),
                        alpha = if (active) 1f else 0.35f
                    )
                }

                Surface(
                    modifier = Modifier.align(rating.corner).padding(horizontal = 20.dp, vertical = 38.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = if (active) 6.dp else 2.dp,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(stringResource(rating.label), Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
