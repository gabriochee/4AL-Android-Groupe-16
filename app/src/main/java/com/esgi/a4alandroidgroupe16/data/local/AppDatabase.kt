package com.esgi.a4alandroidgroupe16.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserEntity::class,
        ReviewEntity::class,
        DeckEntity::class,
        CardEntity::class,
        CardMediaEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
@TypeConverters(FlashcardConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun reviewDao(): ReviewDao
    abstract fun flashcardDao(): FlashcardDao

    companion object{
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS decks (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userId INTEGER NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        targetLanguage TEXT,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(userId) REFERENCES users(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_decks_userId ON decks(userId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cards (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        deckId INTEGER NOT NULL,
                        frontText TEXT NOT NULL,
                        backText TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        state TEXT NOT NULL,
                        dueAt INTEGER,
                        lastReviewedAt INTEGER,
                        stability REAL,
                        difficulty REAL,
                        repetitions INTEGER NOT NULL,
                        lapses INTEGER NOT NULL,
                        FOREIGN KEY(deckId) REFERENCES decks(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cards_deckId ON cards(deckId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_cards_dueAt ON cards(dueAt)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS card_media (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        cardId INTEGER NOT NULL,
                        side TEXT NOT NULL,
                        type TEXT NOT NULL,
                        uri TEXT NOT NULL,
                        position INTEGER NOT NULL,
                        FOREIGN KEY(cardId) REFERENCES cards(id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_card_media_cardId ON card_media(cardId)")
            }
        }

        // volatile pour être demandé par différents threads
        @Volatile
        private var instance: AppDatabase? = null

        // Renvoie la BDD si elle existe sinon la crée et la renvoie
        // Synchronized évite une création par plusieurs threads en même temps
        fun getInstance(context: Context): AppDatabase {
            return instance ?:  synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rappel.db"
                ).addMigrations(MIGRATION_4_5).build().also {
                    instance = it
                }
            }
        }
    }
}
