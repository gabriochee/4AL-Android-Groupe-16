package com.esgi.a4alandroidgroupe16

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import com.esgi.a4alandroidgroupe16.data.local.UserEntity
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewHistoryTest {
    @Test
    fun duplicateReviewKeepsOriginalRatingAfterReopening() = runBlocking {
        // Création de la db de test
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "review-test-${UUID.randomUUID()}.db"
        fun openDatabase() = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .build()

        try {
            val millisPerSecond = 1_000L
            val millisPerDay = 24 * 60 * 60 * millisPerSecond
            val firstReviewedAt = millisPerSecond
            val retryAt = firstReviewedAt + millisPerSecond / 2
            val nextSessionAt = firstReviewedAt + millisPerSecond
            val first = ReviewEntity("session-1", 0, 1, -1, "Hard", firstReviewedAt,
                difficulty = 5.0, stability = 1.0, dueAt = firstReviewedAt + millisPerDay)
            val nextSession = first.copy(sessionId = "session-2", rating = "Good", reviewedAt = nextSessionAt)
            val db = openDatabase()
            try {
                db.userDao().insert(UserEntity(id = first.userId, email = "demo@example.com", password = "demo"))
                //Insertion originale en base
                db.reviewDao().insert(first)
                // Doublon, ne doit pas être compté
                db.reviewDao().insert(first.copy(rating = "Easy", reviewedAt = retryAt))
                // Rating de la même carte mais pour une session différente donc ça passe
                db.reviewDao().insert(nextSession)
            } finally {
                db.close()
            }
            val reopened = openDatabase()
            try {
                // On attend 2 reviews de 2 sessions différentes, sans doublon
                assertEquals(listOf(first, nextSession), reopened.reviewDao().historyForCard(1, -1))
                // On attend une liste vide pour l'utilisateur 2 parce qu'aucune carte n'a été créé
                assertEquals(emptyList<ReviewEntity>(), reopened.reviewDao().historyForCard(2, -1))
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
