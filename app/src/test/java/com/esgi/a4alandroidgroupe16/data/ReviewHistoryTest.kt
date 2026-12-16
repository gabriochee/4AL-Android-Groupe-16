package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.*
import org.junit.Test

class ReviewHistoryTest {
    private val zone = ZoneOffset.ofHours(1)
    private val day = LocalDate.of(2026, 12, 15)
    private val midnight = day.atStartOfDay(zone).toInstant().toEpochMilli()
    private val first = ReviewEntity(
        sessionId = "morning", position = 0, userId = 1, cardId = 1,
        rating = "Good", reviewedAt = midnight, difficulty = 2.0, stability = 1.0, dueAt = 0
    )

    @Test
    fun emptyHistoryHasNoReviewDays() {
        assertTrue(groupReviewsByDay(emptyList(), zone).isEmpty())
    }

    @Test
    fun severalSessionsOnOneDayKeepEveryPassage() {
        val secondCard = first.copy(position = 1, cardId = 2)
        val repeatedCard = first.copy(sessionId = "evening", rating = "Easy")
        val reviews = listOf(first, secondCard, repeatedCard)

        val byDay = groupReviewsByDay(reviews, zone)

        assertEquals(1, byDay.size)
        assertEquals(reviews, byDay[day])
    }

    @Test
    fun aSessionCrossingLocalMidnightCountsForBothDays() {
        val beforeMidnight = first.copy(reviewedAt = midnight - 1)
        val atMidnight = first.copy(position = 1, cardId = 2)

        val byDay = groupReviewsByDay(listOf(beforeMidnight, atMidnight), zone)

        assertEquals(listOf(beforeMidnight), byDay[day.minusDays(1)])
        assertEquals(listOf(atMidnight), byDay[day])
    }
}
