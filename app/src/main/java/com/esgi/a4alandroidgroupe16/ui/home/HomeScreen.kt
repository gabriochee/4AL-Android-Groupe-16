package com.esgi.a4alandroidgroupe16.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R

// L'écran ne fait qu'afficher ce qu'on lui donne : les données viennent du HomeViewModel
@Composable
internal fun HomeScreen(
    dueCount: Int,
    deckCount: Int,
    xp: Int,
    onStartReview: () -> Unit,
    onOpenProgression: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TodayReviewsCard(dueCount, deckCount, onStartReview)
        LevelWidget(levelFor(xp), onOpenProgression)
    }
}

// Carte noire "Révisions du jour"
@Composable
private fun TodayReviewsCard(dueCount: Int, deckCount: Int, onStartReview: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF171717), RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Text(stringResource(R.string.home_today_reviews), color = Color.White, style = MaterialTheme.typography.labelSmall)

        Text(
            text = dueCount.toString(),
            color = Color.White,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(pluralStringResource(R.plurals.home_cards_due, dueCount), color = Color.White)
            Spacer(Modifier.weight(1f))
            Text(pluralStringResource(R.plurals.home_decks, deckCount, deckCount), color = Color.White)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onStartReview,
            // Pas de révision possible s'il n'y a aucune carte à revoir
            enabled = dueCount > 0,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF171717))
        ) {
            Text(stringResource(if (dueCount > 0) R.string.home_start_review else R.string.home_nothing_due))
        }
    }
}

// Widget "Niveau Bronze  320 / 500 XP" avec sa barre de progression, il ouvre l'écran Progression
@Composable
private fun LevelWidget(level: Level, onClick: () -> Unit) {
    val color = gradeColor(level.grade)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            // clip avant clickable pour que l'effet de clic suive les coins arrondis
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF3F3F3))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.home_level, stringResource(level.grade.label)),
                color = color,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = if (level.nextGradeXp != null) stringResource(R.string.home_xp_progress, level.xp, level.nextGradeXp)
                    else stringResource(R.string.home_xp_total, level.xp),
                style = MaterialTheme.typography.labelMedium
            )
        }

        LinearProgressIndicator(
            progress = { level.progress },
            modifier = Modifier.fillMaxWidth(),
            color = color,
            trackColor = Color.White
        )
    }
}

// Couleur de chaque grade, partagée avec l'écran Progression
internal fun gradeColor(grade: Grade): Color = when (grade) {
    Grade.Bronze -> Color(0xFF9C4A1E)
    Grade.Argent -> Color(0xFF8A8A8A)
    Grade.Or -> Color(0xFFD4A017)
}

// Aperçu dans Android Studio, avec les valeurs de la maquette
@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(dueCount = 24, deckCount = 3, xp = 320, onStartReview = {}, onOpenProgression = {}, modifier = Modifier.padding(24.dp))
}
