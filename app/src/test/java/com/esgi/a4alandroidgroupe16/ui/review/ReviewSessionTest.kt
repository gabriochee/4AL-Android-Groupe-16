package com.esgi.a4alandroidgroupe16.ui.review

import org.junit.Assert.*
import org.junit.Test

class ReviewSessionTest {
    private val second: Long = 1000
    private val start = 10 * second

    @Test
    fun summaryIsReadyOnlyAfterBothCardsAreSaved() {
        val session = ReviewSession("daily", 2, start)
        val first = session.recordSavedRating(0, "Again", start + 5 * second)
        assertNull(first)

        val durationSeconds: Long = 60L + 15
        val end = start + durationSeconds * second
        val summary = session.recordSavedRating(1, "Easy", end)

        assertEquals("daily", summary?.sessionId)
        assertEquals(2, summary?.reviewedCards)
        assertEquals(durationSeconds, summary?.durationSeconds)
        assertEquals(4, summary?.xp)
        assertEquals(1, summary?.ratingCounts?.get(ReviewRating.Again))
        assertEquals(0, summary?.ratingCounts?.get(ReviewRating.Hard))
        assertEquals(0, summary?.ratingCounts?.get(ReviewRating.Good))
        assertEquals(1, summary?.ratingCounts?.get(ReviewRating.Easy))
    }

    @Test
    fun retryingTheSamePositionDoesNotCountAnotherCard() {
        val session = ReviewSession("daily", 2, start)
        session.recordSavedRating(0, "Good", start + second)
        val retry = session.recordSavedRating(0, "Again", start + 2 * second)
        assertNull(retry)

        val summary = session.recordSavedRating(1, "Good", start + 3 * second)
        assertEquals(2, summary?.reviewedCards)
        assertEquals(2, summary?.ratingCounts?.get(ReviewRating.Good))
        assertEquals(6, summary?.xp)
    }

    @Test
    fun newSessionWithOnlyOneDueCardStartsFromZero() {
        val previous = ReviewSession("previous", 1, start)
        previous.recordSavedRating(0, "Easy", start + second)

        val nextStart = start + 10 * second
        val session = ReviewSession("next", 1, nextStart)
        val summary = session.recordSavedRating(0, "Hard", nextStart + 2 * second)

        assertEquals(1, summary?.reviewedCards)
        assertEquals(1, summary?.xp)
        assertEquals(2L, summary?.durationSeconds)
        assertEquals(1, summary?.ratingCounts?.get(ReviewRating.Hard))
        assertEquals(0, summary?.ratingCounts?.get(ReviewRating.Easy))
    }
}
