package com.esgi.a4alandroidgroupe16.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase

@Entity(tableName = "definitions", primaryKeys = ["language", "word"])
internal data class DictionaryEntry(
    val language: String,
    val word: String,
    val definition: String
)

@Dao
internal interface DictionaryDao {
    @Query("SELECT * FROM definitions WHERE language = :language AND word = :word")
    suspend fun find(language: String, word: String): DictionaryEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(entry: DictionaryEntry)
}

@Database(entities = [DictionaryEntry::class], version = 3, exportSchema = false)
internal abstract class DictionaryCache : RoomDatabase() {
    abstract fun dictionaryDao(): DictionaryDao
}
