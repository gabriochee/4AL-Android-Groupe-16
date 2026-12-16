package com.esgi.a4alandroidgroupe16.ui.progression

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class BadgeTest {
    private val today = LocalDate.of(2026, 12, 16)

    // Raccourci : les jours de révision, donnés en "il y a n jours"
    private fun daysAgo(days: Iterable<Int>) = days.map { today.minusDays(it.toLong()) }.toSet()

    @Test
    fun noReviewMeansNoLongestStreak() {
        assertEquals(0, longestStreak(emptySet()))
    }

    @Test
    fun longestStreakIsFoundAnywhereInTheHistory() {
        // 2 jours récents, puis 5 jours d'affilée plus anciens, puis 1 jour isolé
        val days = daysAgo(listOf(0, 1) + (10..14) + listOf(20))
        assertEquals(5, longestStreak(days))
    }

    @Test
    fun orderOfTheDaysDoesNotMatter() {
        assertEquals(3, longestStreak(daysAgo(listOf(2, 0, 1))))
    }

    @Test
    fun eachBadgeUnlocksExactlyAtItsThreshold() {
        assertFalse(Badge.ThreeDays.isUnlocked(2))
        assertTrue(Badge.ThreeDays.isUnlocked(3))
        assertFalse(Badge.OneWeek.isUnlocked(6))
        assertTrue(Badge.OneWeek.isUnlocked(7))
        assertFalse(Badge.OneMonth.isUnlocked(29))
        assertTrue(Badge.OneMonth.isUnlocked(30))
    }

    @Test
    fun badgeIsKeptAfterTheStreakIsLost() {
        // 8 jours d'affilée il y a longtemps, rien depuis
        val days = daysAgo(20..27)

        assertEquals(0, currentStreak(days, today))
        assertTrue(Badge.OneWeek.isUnlocked(longestStreak(days)))
    }
}
