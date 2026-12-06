package com.esgi.a4alandroidgroupe16.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, ReviewEntity::class],
    version = 2
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun reviewDao(): ReviewDao

    companion object{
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
                ).build().also {
                    instance = it
                }
            }
        }
    }
}
