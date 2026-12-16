package com.esgi.a4alandroidgroupe16.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.ui.home.xpForRating
import com.esgi.a4alandroidgroupe16.ui.review.ReviewRating
import com.esgi.a4alandroidgroupe16.ui.theme.AppTheme

// Écran "Session terminée" : sans état, il affiche le nombre de cartes par note
@Composable
internal fun SessionSummaryScreen(
    deckName: String,
    ratingCounts: Map<ReviewRating, Int>,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Nombre total de cartes révisées pendant la session
    val cards = ratingCounts.values.sum()
    // XP gagné : la même règle que partout ailleurs, appliquée à chaque note
    val xp = ratingCounts.entries.sumOf { (rating, count) -> xpForRating(rating.name) * count }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(deckName.uppercase(), style = MaterialTheme.typography.labelSmall)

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
                text = stringResource(R.string.summary_xp, xp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = pluralStringResource(R.plurals.summary_cards, cards, cards),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Medium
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

        // Pousse le bouton tout en bas de l'écran
        Spacer(Modifier.weight(1f))

        Button(
            onClick = onBackHome,
            modifier = Modifier.fillMaxWidth()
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

// Aperçu dans Android Studio, avec les valeurs de la maquette écrites en dur
@Preview(showBackground = true, heightDp = 700)
@Composable
private fun SessionSummaryScreenPreview() {
    AppTheme {
        Surface {
            SessionSummaryScreen(
                deckName = "Anglais du quotidien",
                ratingCounts = mapOf(
                    ReviewRating.Again to 1,
                    ReviewRating.Hard to 1,
                    ReviewRating.Good to 7,
                    ReviewRating.Easy to 3
                ),
                onBackHome = {},
                modifier = Modifier.padding(24.dp)
            )
        }
    }
}
