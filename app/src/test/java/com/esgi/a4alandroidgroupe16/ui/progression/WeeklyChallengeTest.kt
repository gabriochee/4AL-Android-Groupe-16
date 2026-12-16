package com.esgi.a4alandroidgroupe16.ui.progression

import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import com.esgi.a4alandroidgroupe16.ui.home.totalXp
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class WeeklyChallengeTest {
    private val monday = LocalDate.of(2026, 12, 14)
    private val sunday = monday.plusDays(6)

    // Raccourci : les n premiers jours de la semaine qui commence ce lundi
    private fun firstDays(count: Int, monday: LocalDate) = List(count) { monday.plusDays(it.toLong()) }.toSet()

    private fun review(rating: String) = ReviewEntity(
        sessionId = "session", position = 0, userId = 1, cardId = 1,
        rating = rating, reviewedAt = 0, difficulty = 2.0, stability = 1.0, dueAt = 0
    )

    @Test
    fun weekGoesFromMondayToSunday() {
        val days = setOf(monday.minusDays(1), monday, sunday, sunday.plusDays(1))
        assertEquals(2, daysReviewedThisWeek(days, today = monday))
        assertEquals(2, daysReviewedThisWeek(days, today = sunday))
    }

    @Test
    fun challengeNeedsFourDays() {
        assertEquals(0, completedChallenges(firstDays(3, monday)))
        assertEquals(1, completedChallenges(firstDays(4, monday)))
    }

    @Test
    fun aFullWeekGivesOnlyOneReward() {
        assertEquals(1, completedChallenges(firstDays(7, monday)))
    }

    @Test
    fun fourDaysSpreadOverTwoWeeksAreNotEnough() {
        // Samedi, dimanche, lundi, mardi : 4 jours d'affilée mais sur deux semaines
        val days = setOf(monday.minusDays(2), monday.minusDays(1), monday, monday.plusDays(1))
        assertEquals(0, completedChallenges(days))
    }

    @Test
    fun weekAcrossTwoYearsIsASingleWeek() {
        // Semaine du lundi 28 décembre 2026 au dimanche 3 janvier 2027
        assertEquals(1, completedChallenges(firstDays(5, LocalDate.of(2026, 12, 28))))
    }

    @Test
    fun totalXpAddsReviewsAndRewards() {
        // 3 jours : 3 cartes Good = 9 XP, pas encore de récompense
        assertEquals(9, totalXp(firstDays(3, monday).associateWith { listOf(review("Good")) }))
        // 4 jours : 4 cartes Good = 12 XP, + 20 XP pour le défi
        assertEquals(32, totalXp(firstDays(4, monday).associateWith { listOf(review("Good")) }))
    }
}
