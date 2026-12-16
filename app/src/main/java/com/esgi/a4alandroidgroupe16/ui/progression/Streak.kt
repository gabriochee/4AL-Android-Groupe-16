package com.esgi.a4alandroidgroupe16.ui.progression

import java.time.LocalDate

// Nombre de jours d'affilée avec au moins une révision
internal fun currentStreak(reviewDays: Set<LocalDate>, today: LocalDate): Int {
    // Tant que la journée n'est pas finie, la série d'hier n'est pas perdue :
    // si on n'a pas encore révisé aujourd'hui, on compte à partir d'hier
    var day = if (today in reviewDays) today else today.minusDays(1)

    var streak = 0
    // On remonte le temps jusqu'au premier jour sans révision
    while (day in reviewDays) {
        streak++
        day = day.minusDays(1)
    }
    return streak
}

// Plus longue série de tout l'historique : contrairement à la série actuelle, elle ne redescend jamais
internal fun longestStreak(reviewDays: Set<LocalDate>): Int {
    var longest = 0
    var streak = 0
    var previous: LocalDate? = null

    for (day in reviewDays.sorted()) {
        // La série continue si ce jour suit directement le précédent, sinon elle repart à 1
        streak = if (previous == day.minusDays(1)) streak + 1 else 1
        longest = maxOf(longest, streak)
        previous = day
    }
    return longest
}
