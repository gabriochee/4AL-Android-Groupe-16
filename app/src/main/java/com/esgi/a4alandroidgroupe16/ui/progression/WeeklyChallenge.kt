package com.esgi.a4alandroidgroupe16.ui.progression

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

// Défi de la semaine : réviser 4 jours différents entre lundi et dimanche rapporte 20 XP
internal const val CHALLENGE_DAYS = 4
internal const val CHALLENGE_XP = 20

// Le lundi de la semaine d'un jour : deux jours sont dans la même semaine s'ils ont le même lundi
private fun mondayOf(day: LocalDate): LocalDate =
    day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

// Nombre de jours différents où l'on a révisé cette semaine
internal fun daysReviewedThisWeek(reviewDays: Set<LocalDate>, today: LocalDate): Int =
    reviewDays.count { mondayOf(it) == mondayOf(today) }

// Nombre de semaines où le défi a été réussi, dans tout l'historique
internal fun completedChallenges(reviewDays: Set<LocalDate>): Int =
    reviewDays.groupBy { mondayOf(it) }.values.count { it.size >= CHALLENGE_DAYS }
