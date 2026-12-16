package com.esgi.a4alandroidgroupe16.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.ui.home.xpForRating
import com.esgi.a4alandroidgroupe16.ui.review.ReviewRating
import java.text.DateFormat
import java.util.Date

// Une carte et la date à laquelle il faudra la revoir
internal data class NextReview(val cardText: String, val dueAt: Long)

// Écran "Session terminée" : sans état, il affiche ce qu'on lui donne
@Composable
internal fun SessionSummaryScreen(
    deckName: String,
    ratingCounts: Map<ReviewRating, Int>,
    durationSeconds: Long,
    nextReviews: List<NextReview>,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Nombre total de cartes révisées pendant la session
    val cards = ratingCounts.values.sum()
    // XP gagné : la même règle que partout ailleurs, appliquée à chaque note
    val xp = ratingCounts.entries.sumOf { (rating, count) -> xpForRating(rating.name) * count }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Cette partie prend toute la place libre et défile : le bouton reste toujours visible en bas
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(deckName.uppercase(), style = MaterialTheme.typography.labelSmall)

            Text(
                text = stringResource(R.string.summary_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            // Carte noire : XP gagné, nombre de cartes et durée
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF171717), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = stringResource(R.string.summary_xp, xp),
                    color = Color.White,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = pluralStringResource(R.plurals.summary_cards, cards, cards),
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = stringResource(R.string.review_duration, durationSeconds / 60, durationSeconds % 60),
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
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
                    RatingBox(rating, ratingCounts[rating] ?: 0, Modifier.weight(1f))
                }
            }

            NextReviewsList(nextReviews)
        }

        Button(
            onClick = onBackHome,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF171717), contentColor = Color.White)
        ) {
            Text(stringResource(R.string.summary_back_home))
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

// Liste "Prochaines révisions", affichée aussi quand il n'y a aucune carte à revoir
@Composable
internal fun NextReviewsList(nextReviews: List<NextReview>) {
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.next_reviews),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        for (review in nextReviews) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(review.cardText, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = dateFormat.format(Date(review.dueAt)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Aperçu dans Android Studio, avec les valeurs de la maquette écrites en dur
@Preview(showBackground = true, heightDp = 700)
@Composable
private fun SessionSummaryScreenPreview() {
    SessionSummaryScreen(
        deckName = "Anglais du quotidien",
        ratingCounts = mapOf(
            ReviewRating.Again to 1,
            ReviewRating.Hard to 1,
            ReviewRating.Good to 7,
            ReviewRating.Easy to 3
        ),
        durationSeconds = 204,
        nextReviews = listOf(NextReview("I look forward to it.", dueAt = 1_797_000_000_000)),
        onBackHome = {},
        modifier = Modifier.padding(24.dp)
    )
}
