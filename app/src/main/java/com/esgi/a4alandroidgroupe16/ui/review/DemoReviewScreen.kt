package com.esgi.a4alandroidgroupe16.ui.review

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.esgi.a4alandroidgroupe16.R

private data class DemoCard(val front: Int, val back: Int)

private val demoCards = listOf(
    DemoCard(R.string.demo_first_front, R.string.demo_first_back),
    DemoCard(R.string.demo_second_front, R.string.demo_second_back)
)

@Composable
fun DemoReviewScreen(onFinish: () -> Unit) {
    // Chaque position correspond à une carte de la session dans l’ordre de passage
    var ratings by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    val cardIndex = ratings.size
    if (cardIndex >= demoCards.size) return
    var showBack by rememberSaveable { mutableStateOf(false) }
    var drag by remember(cardIndex) { mutableStateOf(Offset.Zero) }
    var dragging by remember(cardIndex) { mutableStateOf(false) }
    val card = demoCards[cardIndex]
    fun rate(rating: ReviewRating) {
        if (!showBack || ratings.size != cardIndex) return
        ratings = ArrayList(ratings + rating.name)
        showBack = false
        if (ratings.size == demoCards.size) onFinish()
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
            Text(stringResource(R.string.review_progress, cardIndex + 1, demoCards.size))
            val swipe = Modifier.pointerInput(cardIndex, showBack) {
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
                        if (rating != null) rate(rating)
                    }
                )
            }
            Card(
                onClick = { showBack = !showBack },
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
                        text = stringResource(if (showBack) R.string.review_back else R.string.review_front),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = stringResource(if (showBack) card.back else card.front),
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
            Text(
                text = stringResource(if (showBack) R.string.review_swipe_hint else R.string.review_flip_hint),
                modifier = Modifier.alpha(if (dragging) 0f else 1f)
            )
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
                            0f to color.copy(alpha = 0.95f),
                            0.48f to color.copy(alpha = 0.60f),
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
