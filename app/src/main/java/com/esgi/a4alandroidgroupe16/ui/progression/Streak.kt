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
