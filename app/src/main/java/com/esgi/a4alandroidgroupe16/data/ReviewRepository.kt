package com.esgi.a4alandroidgroupe16.data

import androidx.room.withTransaction
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class ReviewRepository(private val db: AppDatabase) {
    private val dao = db.reviewDao()
    private val zone = ZoneId.systemDefault()
    private val scheduler = ReviewScheduler(zone)

    suspend fun loadDeck(userId: Long, deckId: Long): ReviewDeck? {
        val cardsDao = db.flashcardDao()
        val deck = cardsDao.findDeck(deckId, userId) ?: return null
        val cards = cardsDao.getCards(deckId, userId)
        return textReviewDeck(deck.name, cards)
    }

    // Date de début incluse et date de fin exclue.
    suspend fun getReviews(
        userId: Long,
        from: LocalDate? = null,
        until: LocalDate? = null
    ): List<ReviewEntity> {
        var startMillis = Long.MIN_VALUE
        var endMillis = Long.MAX_VALUE

        if (from != null) startMillis = from.atStartOfDay(zone).toInstant().toEpochMilli()
        if (until != null) endMillis = until.atStartOfDay(zone).toInstant().toEpochMilli()

        return dao.getReviews(userId, startMillis, endMillis)
    }

    suspend fun getReviewsByDay(
        userId: Long,
        from: LocalDate? = null,
        until: LocalDate? = null
    ): Map<LocalDate, List<ReviewEntity>> {
        val reviews = getReviews(userId, from, until)
        return withContext(Dispatchers.Default) {
            groupReviewsByDay(reviews, zone)
        }
    }

    suspend fun dueDates(userId: Long, cardIds: List<Long>): Map<Long, Long?> {
        // cle : id de carte    valeur : temps unix ou null
        val dates = mutableMapOf<Long, Long?>()

        for (id in cardIds) {
            // Dernière révision de l'utilisateur
            val review = latest(userId, id)

            if (review != null) {
                dates[id] = review.dueAt
            } else {
                dates[id] = null
            }
        }
        return dates
    }

    private suspend fun latest(userId: Long, cardId: Long): ReviewEntity? {
        return dao.latestForCard(userId, cardId)
    }

    suspend fun save(review: ReviewAnswer): ReviewEntity = db.withTransaction {
        val existing = dao.findPassage(review.sessionId, review.position)

        if (existing != null) {
            // Un passage déjà enregistré garde sa note et son échéance
            existing
        } else {
            val previous = latest(review.userId, review.cardId)
            // Quand previous = null, c'est la première fois que l'on révise la carte
            // Le maxOf est surtout présent comme un filet de sécurité. On prend la date la plus récente
            val reviewedAt = maxOf(previous?.reviewedAt ?: review.reviewedAt, review.reviewedAt)
            val scheduled = scheduler.schedule(previous, review.copy(reviewedAt = reviewedAt))
            dao.insert(scheduled)
            scheduled
        }
    }
}

internal fun groupReviewsByDay(reviews: List<ReviewEntity>, zone: ZoneId): Map<LocalDate, List<ReviewEntity>> {
    return reviews.groupBy { review -> studyDay(review.reviewedAt, zone) }
}
