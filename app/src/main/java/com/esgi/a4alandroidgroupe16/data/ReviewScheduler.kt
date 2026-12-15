package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import one.felsen.fsrskt.fsrs6.FsrsCalculator
import one.felsen.fsrskt.fsrs6.FsrsRating
import one.felsen.fsrskt.fsrs6.FsrsState
import java.time.Instant
import java.time.ZoneId
import kotlin.math.roundToLong

internal data class ReviewAnswer(
    val sessionId: String,
    val position: Int,
    val userId: Long,
    val cardId: Long,
    val rating: String,
    val fsrsRating: FsrsRating,
    val reviewedAt: Long
)

internal class ReviewScheduler(private val zone: ZoneId = ZoneId.systemDefault()) {
    private val calculator = FsrsCalculator()
    private val millisPerDay: Double = 24.0 * 60 * 60 * 1000

    fun schedule(previous: ReviewEntity?, review: ReviewAnswer): ReviewEntity {
        // calcul l'état de la carte estimé par FSRS avant la révision
        val state = if (previous != null) {
            FsrsState(previous.difficulty, previous.stability)
        } else null

        // temps écoulé depuis la dernière révision de la carte
        var elapsed = 0.0
        if (previous != null && review.reviewedAt > previous.reviewedAt) {
            elapsed = (review.reviewedAt - previous.reviewedAt) / millisPerDay
        }

        // Est-ce que les 2 dernières révisions eurent lieu le même jour ? C'est important pour le calcul de FSRS
        val sameDay = previous != null && studyDay(previous.reviewedAt, zone) == studyDay(review.reviewedAt, zone)
        // Prochaine échéance pour réviser la carte
        val next = calculator.review(state, review.fsrsRating, elapsed, sameDay)

        return ReviewEntity(
            sessionId = review.sessionId,
            position = review.position,
            userId = review.userId,
            cardId = review.cardId,
            rating = review.rating,
            reviewedAt = review.reviewedAt,
            difficulty = next.difficulty,
            stability = next.stability,
            // La stabilité est la durée, en jours, jusqu'à laquelle le cerveau à 90% de chances
            // de se souvenir d'une connaissance. Ici on ajoute la stabilité calculée pour définir
            // une nouvelle date de révision
            dueAt = review.reviewedAt + (next.stability * millisPerDay).roundToLong()
        )
    }
}

// FSRS et la progression utilisent le même jour local pour une révision.
internal fun studyDay(time: Long, zone: ZoneId) =
    Instant.ofEpochMilli(time).atZone(zone).toLocalDate()

internal fun isDue(dueAt: Long?, now: Long): Boolean = dueAt == null || dueAt <= now
