package com.esgi.a4alandroidgroupe16.ui.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.ui.summary.NextReview
import com.esgi.a4alandroidgroupe16.ui.summary.NextReviewsList
import com.esgi.a4alandroidgroupe16.ui.summary.SessionSummaryScreen

@Composable
internal fun DemoReviewScreen(userId: Long, deck: DemoDeckVariant, reviewViewModel: ReviewViewModel, onFinish: () -> Unit) {
    val cardIndex = reviewViewModel.cardIndex
    val sessionCards = reviewViewModel.sessionCards

    if (reviewViewModel.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    if (reviewViewModel.loadFailed) {
        Column(Modifier.padding(22.dp)) {
            Text(stringResource(R.string.schedule_load_failed))
            Button(onClick = { reviewViewModel.startSession(userId, deck) }) { Text(stringResource(R.string.retry_review)) }
        }
        return
    }

    if (cardIndex >= sessionCards.size) {
        // Les cartes jamais révisées n'ont pas encore de date, on ne les affiche pas
        val nextReviews = deck.cards.mapNotNull { demoCard ->
            val dueAt = reviewViewModel.dueDates[demoCard.id]
            if (dueAt != null) NextReview(stringResource(demoCard.front), dueAt) else null
        }

        // Le bilan n'existe que si une session vient d'être terminée
        val summary = reviewViewModel.summary
        if (summary != null) {
            SessionSummaryScreen(
                deckName = stringResource(R.string.demo_review_title),
                ratingCounts = summary.ratingCounts,
                durationSeconds = summary.durationSeconds,
                nextReviews = nextReviews,
                onBackHome = onFinish,
                modifier = Modifier.padding(24.dp)
            )
            return
        }

        Column(
            Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(stringResource(R.string.no_due_cards), style = MaterialTheme.typography.headlineSmall)
                NextReviewsList(nextReviews)
            }

            Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.close_review))
            }
        }
        return
    }

    val showBack = reviewViewModel.showBack
    var drag by remember(cardIndex) { mutableStateOf(Offset.Zero) }
    var dragging by remember(cardIndex) { mutableStateOf(false) }
    val card = deck.cards.first { it.id == sessionCards[cardIndex] }
    val dictionary: DictionaryViewModel = viewModel()
    val definition = dictionary.definition

    if (definition != null) {
        DefinitionSheet(definition, onDismiss = dictionary::close, onRetry = { dictionary.open(deck.target, definition.word) })
    }

    // Sans clipToBounds, la carte se dessine au dessus de la barre des taches
    Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.demo_review_title),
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
                            reviewViewModel.saveRating(userId, card.id, cardIndex, rating)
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
                    Text(
                        text = if (showBack) stringResource(R.string.review_back, stringResource(deck.backLanguage.label))
                            else stringResource(R.string.review_front, stringResource(deck.target.label)),
                        style = MaterialTheme.typography.labelLarge
                    )

                    if (showBack) {
                        Text(stringResource(card.back), style = MaterialTheme.typography.headlineSmall)
                    } else {
                        DictionaryCardText(stringResource(card.front)) { word -> dictionary.open(deck.target, word) }
                    }
                }
            }
            val hint = when {

                reviewViewModel.isSaving -> R.string.review_saving

                showBack -> R.string.review_swipe_hint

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
                    color = Color.White,
                    contentColor = Color(0xFF171717),
                    shadowElevation = if (active) 6.dp else 2.dp,
                    border = BorderStroke(1.dp, if (active) Color.DarkGray else Color.LightGray)
                ) {
                    Text(stringResource(rating.label), Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                        fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
