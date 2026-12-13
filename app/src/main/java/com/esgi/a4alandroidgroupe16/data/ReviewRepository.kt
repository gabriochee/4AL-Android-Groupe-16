package com.esgi.a4alandroidgroupe16.data

import androidx.room.withTransaction
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity

internal class ReviewRepository(private val db: AppDatabase) {
    private val dao = db.reviewDao()
    private val scheduler = ReviewScheduler()

    // Renvoie les dates de révisions de chaque carte pour un utilisateur précis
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
