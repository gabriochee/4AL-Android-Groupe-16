package com.esgi.a4alandroidgroupe16.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ReviewDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(review: ReviewEntity)

    @Query("SELECT * FROM reviews WHERE sessionId = :sessionId AND position = :position")
    suspend fun findPassage(sessionId: String, position: Int): ReviewEntity?

    @Query("""
        SELECT * FROM reviews
        WHERE userId = :userId AND cardId > 0
        AND reviewedAt >= :startMillis AND reviewedAt < :endMillis
        ORDER BY reviewedAt, rowid
    """)
    suspend fun getReviews(userId: Long, startMillis: Long, endMillis: Long): List<ReviewEntity>

    @Query("SELECT * FROM reviews WHERE userId = :userId AND cardId = :cardId ORDER BY reviewedAt DESC, rowid DESC LIMIT 1")
    suspend fun latestForCard(userId: Long, cardId: Long): ReviewEntity?

    @Query("SELECT * FROM reviews WHERE userId = :userId AND cardId = :cardId ORDER BY reviewedAt, rowid")
    suspend fun historyForCard(userId: Long, cardId: Long): List<ReviewEntity>

    // Toutes les notes données par l'utilisateur, pour calculer son XP
    @Query("SELECT rating FROM reviews WHERE userId = :userId AND cardId > 0")
    suspend fun ratingsForUser(userId: Long): List<String>
}
