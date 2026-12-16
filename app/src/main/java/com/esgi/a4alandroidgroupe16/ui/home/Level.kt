
package com.esgi.a4alandroidgroupe16.ui.home

import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import com.esgi.a4alandroidgroupe16.ui.progression.CHALLENGE_XP
import com.esgi.a4alandroidgroupe16.ui.progression.completedChallenges
import java.time.LocalDate

// Les grades, du plus bas au plus haut, avec l'XP minimum pour les atteindre
internal enum class Grade(val label: Int, val minXp: Int) {
    Bronze(R.string.grade_bronze, 0),
    Argent(R.string.grade_silver, 500),
    Or(R.string.grade_gold, 1500)
}

// Règle définie ensemble : +1 XP par carte révisée, +2 XP de plus si la carte est notée Good ou Easy
internal fun xpForRating(rating: String): Int {
    val bonus = if (rating == "Good" || rating == "Easy") 2 else 0
    return 1 + bonus
}

// XP total, utilisé par l'accueil et l'écran Progression : les révisions + les défis réussis.
// Une semaine réussie n'est comptée qu'une fois, donc sa récompense n'est jamais donnée en double
internal fun totalXp(reviewsByDay: Map<LocalDate, List<ReviewEntity>>): Int {
    val reviewsXp = reviewsByDay.values.flatten().sumOf { xpForRating(it.rating) }
    val challengesXp = completedChallenges(reviewsByDay.keys) * CHALLENGE_XP
    return reviewsXp + challengesXp
}

// Ce que le widget de niveau affiche : le grade actuel, l'XP total et l'XP du prochain grade
internal data class Level(val grade: Grade, val xp: Int, val nextGradeXp: Int?) {
    // Remplissage de la barre entre 0 et 1 (barre pleine quand on a atteint le dernier grade)
    val progress: Float
        get() = if (nextGradeXp == null) 1f else xp.toFloat() / nextGradeXp
}

internal fun levelFor(xp: Int): Level {
    // Le grade actuel est le plus haut dont on a atteint le minimum
    val grade = Grade.entries.last { xp >= it.minXp }
    // Le grade suivant, ou null si on est déjà au plus haut
    val next = Grade.entries.getOrNull(grade.ordinal + 1)
    return Level(grade, xp, next?.minXp)
}
