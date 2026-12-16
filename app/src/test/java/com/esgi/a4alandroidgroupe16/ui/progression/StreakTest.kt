package com.esgi.a4alandroidgroupe16.ui.progression

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakTest {
    private val today = LocalDate.of(2026, 12, 16)

    // Raccourci : les jours de révision, donnés en "il y a n jours"
    private fun daysAgo(vararg days: Long) = days.map { today.minusDays(it) }.toSet()

    @Test
    fun noReviewMeansNoStreak() {
        assertEquals(0, currentStreak(emptySet(), today))
    }

    @Test
    fun consecutiveDaysAreCounted() {
        assertEquals(4, currentStreak(daysAgo(0, 1, 2, 3), today))
    }

    @Test
    fun streakIsKeptUntilTheEndOfTheDay() {
        assertEquals(3, currentStreak(daysAgo(1, 2, 3), today))
    }

    @Test
    fun aFullMissedDayResetsTheStreak() {
        assertEquals(0, currentStreak(daysAgo(2, 3, 4), today))
    }

    @Test
    fun countingStopsAtTheFirstGap() {
        assertEquals(2, currentStreak(daysAgo(0, 1, 3, 4, 5), today))
    }
}
