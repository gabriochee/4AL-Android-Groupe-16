package com.esgi.a4alandroidgroupe16.ui.progression

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.ui.home.Grade
import com.esgi.a4alandroidgroupe16.ui.home.Level
import com.esgi.a4alandroidgroupe16.ui.home.gradeColor
import com.esgi.a4alandroidgroupe16.ui.home.levelFor
import com.esgi.a4alandroidgroupe16.ui.theme.AppTheme
import com.esgi.a4alandroidgroupe16.ui.theme.Ink

// Écran "Niveaux et défis" : sans état, il affiche ce qu'on lui donne
@Composable
internal fun ProgressionScreen(xp: Int, streak: Int, onBack: () -> Unit, modifier: Modifier = Modifier) {
    // On réutilise le même calcul de niveau que l'accueil
    val level = levelFor(xp)

    Column(modifier = modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
            Text(stringResource(R.string.progression_back))
        }

        Text(
            text = stringResource(R.string.progression_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        GradeCard(level)

        Text(
            text = stringResource(R.string.progression_streak_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        StreakCard(streak)

        XpRulesCard()
    }
}

// Bloc gris : grade actuel, XP, barre, XP restant et les 3 pastilles de grades
@Composable
private fun GradeCard(level: Level) {
    val color = gradeColor(level.grade)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.progression_grade, stringResource(level.grade.label)),
                color = color,
                style = MaterialTheme.typography.headlineSmall,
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

        // XP qui manque pour le grade suivant (rien à afficher au grade le plus haut)
        if (level.nextGradeXp != null) {
            Text(
                text = stringResource(R.string.progression_next_level, level.nextGradeXp - level.xp),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Les 3 grades, chacun dans sa couleur, comme sur la maquette
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (grade in Grade.entries) {
                val badgeColor = when (grade) {
                    Grade.Bronze -> colorResource(R.color.badge_bronze)
                    Grade.Argent -> colorResource(R.color.badge_silver)
                    Grade.Or -> colorResource(R.color.badge_gold)
                }
                Text(
                    text = stringResource(grade.label),
                    color = if (grade == Grade.Bronze) Color.White else Ink,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .background(badgeColor, RoundedCornerShape(50))
                        .padding(vertical = 6.dp)
                        .wrapContentWidth(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

// Carte bordée : ★ dans un rond + "4 jours d'affilée"
@Composable
private fun StreakCard(streak: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "★",
            modifier = Modifier
                .size(32.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
                .wrapContentSize(Alignment.Center)
        )
        Text(
            text = pluralStringResource(R.plurals.progression_streak_days, streak, streak),
            fontWeight = FontWeight.Medium
        )
    }
}

// Carte qui rappelle les règles pour gagner de l'XP
@Composable
private fun XpRulesCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(stringResource(R.string.progression_xp_rules_title), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.progression_xp_rule_card), style = MaterialTheme.typography.bodySmall)
        Text(stringResource(R.string.progression_xp_rule_bonus), style = MaterialTheme.typography.bodySmall)
    }
}

// Aperçu dans Android Studio, avec les valeurs de la maquette écrites en dur
@Preview(showBackground = true)
@Composable
private fun ProgressionScreenPreview() {
    AppTheme {
        Surface {
            ProgressionScreen(xp = 320, streak = 4, onBack = {}, modifier = Modifier.padding(24.dp))
        }
    }
}
