package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.ui.review.ReviewRating
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlin.math.roundToLong
import org.junit.Assert.*
import org.junit.Test

class ReviewSchedulerTest {
    private val millisPerDay = 24 * 60 * 60 * 1_000L
    private val scheduler = ReviewScheduler(ZoneOffset.UTC)
    private val first = ReviewAnswer(
        sessionId = "session-1", position = 0, userId = 1, cardId = -1,
        rating = "Again", fsrsRating = ReviewRating.Again.fsrsRating, reviewedAt = 0L
    )

    private fun answer(rating: ReviewRating) =
        first.copy(rating = rating.name, fsrsRating = rating.fsrsRating)

    @Test
    fun firstReviewUsesTheFsrsIntervalForEachRating() {
        // Stabilités initiales par défaut de FSRS-6
        val againInitialStabilityDays = 0.212
        val hardInitialStabilityDays = 1.2931
        val goodInitialStabilityDays = 2.3065
        val easyInitialStabilityDays = 8.2956

        val initialStabilityDays = mapOf(
            ReviewRating.Again to againInitialStabilityDays,
            ReviewRating.Hard to hardInitialStabilityDays,
            ReviewRating.Good to goodInitialStabilityDays,
            ReviewRating.Easy to easyInitialStabilityDays
        )
        for ((rating, stabilityDays) in initialStabilityDays) {
            val expectedIntervalMillis = (stabilityDays * millisPerDay).roundToLong()
            val review = scheduler.schedule(null, answer(rating))
            assertEquals(rating.name, review.rating)
            assertEquals(rating.name, first.reviewedAt + expectedIntervalMillis, review.dueAt)
        }
    }

    @Test
    fun cardBecomesDueAtItsScheduledTime() {
        val again = scheduler.schedule(null, first).dueAt
        val easy = scheduler.schedule(null, answer(ReviewRating.Easy)).dueAt
        assertTrue(isDue(null, first.reviewedAt))
        val justBeforeDue = again - 1L
        assertFalse(isDue(again, justBeforeDue))
        assertTrue(isDue(again, again))
        assertFalse(isDue(easy, again))
        assertTrue(isDue(easy, easy))
    }

    @Test
    fun localMidnightSeparatesTwoReviewDays() {
        val localScheduler = ReviewScheduler(ZoneOffset.ofHours(1))
        val tenMinutesMillis = 10 * 60 * 1_000L
        fun stabilityAfterTenMinutes(start: String): Double {
            val time = OffsetDateTime.parse(start).toInstant().toEpochMilli()
            val previous = localScheduler.schedule(null, first.copy(reviewedAt = time))
            val next = answer(ReviewRating.Good).copy(reviewedAt = time + tenMinutesMillis)
            return localScheduler.schedule(previous, next).stability
        }

        val acrossMidnight = stabilityAfterTenMinutes("2026-12-07T23:55:00+01:00")
        val sameDate = stabilityAfterTenMinutes("2026-12-08T00:05:00+01:00")
        assertNotEquals(sameDate, acrossMidnight)
    }

    @Test
    fun secondReviewUsesThePreviousFsrsState() {
        val second = answer(ReviewRating.Good).copy(sessionId = "session-2", reviewedAt = first.reviewedAt + millisPerDay)
        val savedFirst = scheduler.schedule(null, first)
        val savedSecond = scheduler.schedule(savedFirst, second)
        assertNotEquals(scheduler.schedule(null, second).stability, savedSecond.stability)
    }
}
