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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.ui.theme.AppTheme
import com.esgi.a4alandroidgroupe16.ui.theme.Ink
import com.esgi.a4alandroidgroupe16.ui.theme.LightPanel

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
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.primaryContainer, RoundedCornerShape(20.dp))
            .padding(20.dp)
    ) {
        Text(stringResource(R.string.home_today_reviews), color = colors.onPrimaryContainer, style = MaterialTheme.typography.labelSmall)

        Text(
            text = dueCount.toString(),
            color = colors.onPrimaryContainer,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(pluralStringResource(R.plurals.home_cards_due, dueCount), color = colors.onPrimaryContainer)
            Spacer(Modifier.weight(1f))
            Text(pluralStringResource(R.plurals.home_decks, deckCount, deckCount), color = colors.onPrimaryContainer)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onStartReview,
            // Pas de révision possible s'il n'y a aucune carte à revoir
            enabled = dueCount > 0,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = LightPanel,
                contentColor = Ink,
                disabledContainerColor = colors.onPrimaryContainer.copy(alpha = 0.12f),
                disabledContentColor = colors.onPrimaryContainer.copy(alpha = 0.8f)
            )
        ) {
            Text(stringResource(if (dueCount > 0) R.string.home_start_review else R.string.home_nothing_due))
        }
    }
}

// Widget "Niveau Bronze  320 / 500 XP" avec sa barre de progression
@Composable
private fun LevelWidget(level: Level, onClick: () -> Unit) {
    val color = gradeColor(level.grade)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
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
            trackColor = MaterialTheme.colorScheme.surface
        )
    }
}

// Couleur de chaque grade, partagée avec l'écran Progression
@Composable
internal fun gradeColor(grade: Grade): Color = when (grade) {
    Grade.Bronze -> colorResource(R.color.grade_bronze)
    Grade.Argent -> colorResource(R.color.grade_silver)
    Grade.Or -> colorResource(R.color.grade_gold)
}

// Aperçu dans Android Studio, avec les valeurs de la maquette
@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    AppTheme {
        Surface {
            HomeScreen(dueCount = 24, deckCount = 3, xp = 320, onStartReview = {}, onOpenProgression = {}, modifier = Modifier.padding(24.dp))
        }
    }
}
