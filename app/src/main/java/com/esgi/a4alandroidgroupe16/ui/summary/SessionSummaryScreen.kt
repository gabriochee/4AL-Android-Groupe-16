package com.esgi.a4alandroidgroupe16.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.local.ReviewCard
import com.esgi.a4alandroidgroupe16.ui.review.ReviewSessionSummary
import com.esgi.a4alandroidgroupe16.ui.review.ReviewRating
import com.esgi.a4alandroidgroupe16.ui.theme.AppTheme
import java.text.DateFormat
import java.util.Date

// Écran "Session terminée" : sans état, il affiche le nombre de cartes par note
@Composable
internal fun SessionSummaryScreen(
    summary: ReviewSessionSummary?,
    isDailyReview: Boolean,
    upcomingCards: List<ReviewCard>,
    dueDate: (ReviewCard) -> Long?,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                if (summary == null) {
                    Text(stringResource(R.string.no_due_cards), style = MaterialTheme.typography.headlineSmall)
                } else {
                    val title = if (isDailyReview) {
                        stringResource(R.string.home_today_reviews)
                    } else {
                        upcomingCards.first().deck.name
                    }
                    SummaryDetails(title, summary)
                }
            }

            if (upcomingCards.isNotEmpty()) {
                item {
                    Text(stringResource(R.string.next_reviews), style = MaterialTheme.typography.titleMedium)
                }
            }

            items(upcomingCards, key = { it.cardId }) { card ->
                val dueAt = dueDate(card)
                if (dueAt != null) {
                    val date = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(dueAt))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isDailyReview) {
                            Text(card.deck.name, style = MaterialTheme.typography.labelSmall)
                        }
                        Text(card.front, style = MaterialTheme.typography.titleSmall)
                        Text(date, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(if (isDailyReview) R.string.summary_back_home else R.string.summary_back_deck))
        }
    }
}

@Composable
private fun SummaryDetails(title: String, summary: ReviewSessionSummary) {
    val cardsLabel = if (summary.reviewedCards == 1) R.string.reviewed_card else R.string.reviewed_cards
    val minutes = summary.durationSeconds / 60
    val seconds = summary.durationSeconds % 60

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall)

        Text(
            text = stringResource(R.string.summary_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        // Carte noire : XP gagné et nombre de cartes
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.summary_xp, summary.xp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(cardsLabel, summary.reviewedCards),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = stringResource(R.string.review_duration, minutes, seconds),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text(
            text = stringResource(R.string.summary_ratings_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Une case par note : Again, Hard, Good, Easy
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (rating in ReviewRating.entries) {
                RatingBox(rating, summary.ratingCounts[rating] ?: 0, Modifier.weight(1f))
            }
        }
    }
}

// Case avec le nombre de cartes et le nom de la note, sur un fond légèrement teinté de la couleur du halo
@Composable
private fun RatingBox(rating: ReviewRating, count: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(colorResource(rating.haloColor).copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(count.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(stringResource(rating.label), style = MaterialTheme.typography.labelSmall)
    }
}

// Aperçu dans Android Studio, avec les valeurs de la maquette écrites en dur
@Preview(showBackground = true, heightDp = 700)
@Composable
private fun SessionSummaryScreenPreview() {
    AppTheme {
        Surface {
            SessionSummaryScreen(
                summary = ReviewSessionSummary(
                    sessionId = "preview",
                    reviewedCards = 12,
                    durationSeconds = 125,
                    xp = 32,
                    ratingCounts = mapOf(
                        ReviewRating.Again to 1,
                        ReviewRating.Hard to 1,
                        ReviewRating.Good to 7,
                        ReviewRating.Easy to 3
                    )
                ),
                isDailyReview = true,
                upcomingCards = emptyList(),
                dueDate = { it.reviewDueAt },
                onFinish = {},
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}
