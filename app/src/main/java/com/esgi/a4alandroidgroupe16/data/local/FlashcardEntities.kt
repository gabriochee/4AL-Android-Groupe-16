package com.esgi.a4alandroidgroupe16.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.TypeConverter

enum class DeckType { CLASSIC, LANGUAGE }
enum class CardSide { FRONT, BACK }
enum class MediaType { IMAGE, AUDIO, LINK }
enum class CardReviewState { NEW, LEARNING, REVIEW, RELEARNING }

@Entity(
    tableName = "decks",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("userId")],
)
data class DeckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val type: DeckType = DeckType.CLASSIC,
    val targetLanguage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("deckId"), Index("dueAt")],
)
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deckId: Long,
    val frontText: String = "",
    val backText: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val state: CardReviewState = CardReviewState.NEW,
    val dueAt: Long? = null,
    val lastReviewedAt: Long? = null,
    val stability: Double? = null,
    val difficulty: Double? = null,
    val repetitions: Int = 0,
    val lapses: Int = 0,
)

@Entity(
    tableName = "card_media",
    foreignKeys = [
        ForeignKey(
            entity = CardEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("cardId")],
)
data class CardMediaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardId: Long,
    val side: CardSide,
    val type: MediaType,
    val uri: String,
    val position: Int = 0,
)

data class CardWithMedia(
    @Embedded val card: CardEntity,
    @Relation(parentColumn = "id", entityColumn = "cardId")
    val media: List<CardMediaEntity>,
)

class FlashcardConverters {
    @TypeConverter
    fun deckTypeToString(value: DeckType): String = value.name

    @TypeConverter
    fun stringToDeckType(value: String): DeckType = DeckType.valueOf(value)

    @TypeConverter
    fun cardSideToString(value: CardSide): String = value.name

    @TypeConverter
    fun stringToCardSide(value: String): CardSide = CardSide.valueOf(value)

    @TypeConverter
    fun mediaTypeToString(value: MediaType): String = value.name

    @TypeConverter
    fun stringToMediaType(value: String): MediaType = MediaType.valueOf(value)

    @TypeConverter
    fun reviewStateToString(value: CardReviewState): String = value.name

    @TypeConverter
    fun stringToReviewState(value: String): CardReviewState = CardReviewState.valueOf(value)
}
