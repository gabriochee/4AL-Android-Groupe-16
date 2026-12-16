package com.esgi.a4alandroidgroupe16.ui.progression

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

// Écran "Niveaux et défis" : sans état, il affiche ce qu'on lui donne
@Composable
internal fun ProgressionScreen(
    xp: Int,
    streak: Int,
    longestStreak: Int,
    challengeDays: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // On réutilise le même calcul de niveau que l'accueil
    val level = levelFor(xp)

    // L'écran défile pour que tout reste accessible sur un petit téléphone
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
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

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (badge in Badge.entries) {
                BadgeBox(badge, badge.isUnlocked(longestStreak), Modifier.weight(1f))
            }
        }

        Text(
            text = stringResource(R.string.progression_challenge_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        ChallengeCard(challengeDays)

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
            .background(Color(0xFFF3F3F3), RoundedCornerShape(16.dp))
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
            trackColor = Color.White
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
                Text(
                    text = stringResource(grade.label),
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .weight(1f)
                        .background(gradeColor(grade), RoundedCornerShape(50))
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
            .border(BorderStroke(1.dp, Color(0xFFE0E0E0)), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "★",
            modifier = Modifier
                .size(32.dp)
                .background(Color(0xFFF3F3F3), CircleShape)
                .wrapContentSize(Alignment.Center)
        )
        Text(
            text = pluralStringResource(R.plurals.progression_streak_days, streak, streak),
            fontWeight = FontWeight.Medium
        )
    }
}

// Un badge : étoile dorée s'il est débloqué, grise sinon
@Composable
private fun BadgeBox(badge: Badge, unlocked: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFFF3F3F3), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "★",
            color = if (unlocked) gradeColor(Grade.Or) else Color(0xFFBDBDBD),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = stringResource(R.string.progression_badge_days, badge.days),
            style = MaterialTheme.typography.labelLarge
        )
        // L'état est aussi écrit, pour ne pas dépendre seulement de la couleur
        Text(
            text = stringResource(if (unlocked) R.string.progression_badge_unlocked else R.string.progression_badge_locked),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

// Carte du défi : "Réviser 4 jours différents  2 / 4", sa barre et sa récompense
@Composable
private fun ChallengeCard(daysReviewed: Int) {
    // Au-delà de 4 jours le défi est déjà réussi, on reste sur "4 / 4"
    val days = minOf(daysReviewed, CHALLENGE_DAYS)
    val completed = days == CHALLENGE_DAYS

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, Color(0xFFE0E0E0)), RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.progression_challenge_goal, CHALLENGE_DAYS),
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium
            )
            Text(
                text = stringResource(R.string.progression_challenge_progress, days, CHALLENGE_DAYS),
                style = MaterialTheme.typography.labelMedium
            )
        }

        LinearProgressIndicator(
            progress = { days.toFloat() / CHALLENGE_DAYS },
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFF171717),
            trackColor = Color(0xFFF3F3F3)
        )

        Text(
            text = stringResource(
                if (completed) R.string.progression_challenge_done else R.string.progression_challenge_reward,
                CHALLENGE_XP
            ),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// Carte qui rappelle les règles pour gagner de l'XP
@Composable
private fun XpRulesCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, Color(0xFFE0E0E0)), RoundedCornerShape(16.dp))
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
    ProgressionScreen(
        xp = 320,
        streak = 4,
        longestStreak = 8,
        challengeDays = 2,
        onBack = {},
        modifier = Modifier.padding(24.dp)
    )
}
