package com.esgi.a4alandroidgroupe16.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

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

    @Transaction
    @Query("SELECT * FROM cards WHERE deckId = :deckId ORDER BY id")
    fun observeCards(deckId: Long): Flow<List<CardWithMedia>>

    @Transaction
    @Query(
        """
        SELECT cards.* FROM cards
        INNER JOIN decks ON decks.id = cards.deckId
        WHERE cards.id = :cardId AND decks.userId = :userId
        """
    )
    fun observeCard(cardId: Long, userId: Long): Flow<CardWithMedia?>

    @Insert
    suspend fun insertCard(card: CardEntity): Long

    @Update
    suspend fun updateCard(card: CardEntity)

    @Delete
    suspend fun deleteCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMedia(media: CardMediaEntity): Long

    @Query("DELETE FROM card_media WHERE cardId = :cardId")
    suspend fun deleteMediaForCard(cardId: Long)
}
