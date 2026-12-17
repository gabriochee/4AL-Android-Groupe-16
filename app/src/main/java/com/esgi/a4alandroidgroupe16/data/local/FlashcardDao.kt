package com.esgi.a4alandroidgroupe16.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

private const val REVIEW_DUE_DATE = """
    (
        SELECT reviews.dueAt FROM reviews
        WHERE reviews.userId = :userId AND reviews.cardId = cards.id
        ORDER BY reviews.reviewedAt DESC, reviews.rowid DESC LIMIT 1
    ) AS reviewDueAt
"""

private const val CARDS_WITH_DUE_DATE = """
    SELECT cards.*, $REVIEW_DUE_DATE
    FROM cards
    INNER JOIN decks ON decks.id = cards.deckId
    WHERE decks.userId = :userId
"""

private const val CARDS_FOR_DECK = CARDS_WITH_DUE_DATE + " AND cards.deckId = :deckId ORDER BY cards.id"

@Dao
interface FlashcardDao {
    @Query("SELECT * FROM decks WHERE userId = :userId ORDER BY name COLLATE NOCASE, id")
    fun observeDecks(userId: Long): Flow<List<DeckEntity>>

    @Query("SELECT * FROM decks WHERE id = :deckId AND userId = :userId")
    fun observeDeck(deckId: Long, userId: Long): Flow<DeckEntity?>

    @Query("SELECT * FROM decks WHERE id = :deckId AND userId = :userId")
    suspend fun findDeck(deckId: Long, userId: Long): DeckEntity?

    @Insert
    suspend fun insertDeck(deck: DeckEntity): Long

    @Update
    suspend fun updateDeck(deck: DeckEntity)

    @Query("DELETE FROM decks WHERE id = :deckId AND userId = :userId")
    suspend fun deleteDeck(deckId: Long, userId: Long): Int

    @Query(
        """
        SELECT card_media.uri FROM card_media
        INNER JOIN cards ON cards.id = card_media.cardId
        WHERE cards.deckId = :deckId
        AND cards.deckId IN (SELECT id FROM decks WHERE userId = :userId)
        """
    )
    suspend fun mediaUrisForDeck(deckId: Long, userId: Long): List<String>

    @Transaction
    @Query(CARDS_FOR_DECK)
    fun observeCards(deckId: Long, userId: Long): Flow<List<CardWithMedia>>

    @Transaction
    @Query(CARDS_FOR_DECK)
    suspend fun getCards(deckId: Long, userId: Long): List<CardWithMedia>

    @Transaction
    @Query("""
        SELECT decks.*, cards.id AS cardId, cards.frontText AS front, cards.backText AS back,
               $REVIEW_DUE_DATE
        FROM cards
        INNER JOIN decks ON decks.id = cards.deckId
        WHERE decks.userId = :userId
        ORDER BY decks.name COLLATE NOCASE, decks.id, cards.id
    """)
    suspend fun getReviewCards(userId: Long): List<ReviewCard>

    @Transaction
    @Query(CARDS_WITH_DUE_DATE + " AND cards.id = :cardId")
    fun observeCard(cardId: Long, userId: Long): Flow<CardWithMedia?>

    @Query(
        """
        SELECT card_media.uri FROM card_media
        INNER JOIN cards ON cards.id = card_media.cardId
        INNER JOIN decks ON decks.id = cards.deckId
        WHERE cards.id = :cardId AND decks.userId = :userId
        """
    )
    suspend fun mediaUrisForCard(cardId: Long, userId: Long): List<String>

    @Query("SELECT EXISTS(SELECT 1 FROM card_media WHERE uri = :uri)")
    suspend fun isMediaUriReferenced(uri: String): Boolean

    @Insert
    suspend fun insertCard(card: CardEntity): Long

    @Query(
        """
        DELETE FROM cards
        WHERE id = :cardId
        AND deckId IN (SELECT id FROM decks WHERE userId = :userId)
        """
    )
    suspend fun deleteCardForUser(cardId: Long, userId: Long): Int

    @Update
    suspend fun updateCard(card: CardEntity)

    @Delete
    suspend fun deleteCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMedia(media: CardMediaEntity): Long

    @Query("DELETE FROM card_media WHERE cardId = :cardId")
    suspend fun deleteMediaForCard(cardId: Long)
}
