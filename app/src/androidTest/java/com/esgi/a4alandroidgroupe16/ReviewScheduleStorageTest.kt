package com.esgi.a4alandroidgroupe16

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.ReviewAnswer
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.UserEntity
import one.felsen.fsrskt.fsrs6.FsrsRating
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ReviewScheduleStorageTest {
    @Test
    fun reviewKeepsItsDueDateAfterRetryAndReopening() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "schedule-test-${UUID.randomUUID()}.db"
        fun openDatabase() = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .build()

        try {
            val cards = listOf(-1L, -2L)
            val millisPerDay = 24 * 60 * 60 * 1_000L
            val next = ReviewAnswer("new", 0, 1, -1, "Easy", FsrsRating.EASY, reviewedAt = millisPerDay)
            val db = openDatabase()
            val nextDue: Long
            try {
                db.userDao().insert(UserEntity(id = 1, email = "demo@example.com", password = "demo"))
                val repository = ReviewRepository(db)
                val dates = repository.dueDates(1, cards)
                assertNull(dates[-1L])
                assertNull(dates[-2L])
                nextDue = repository.save(next)
                assertTrue(nextDue > next.reviewedAt)
                assertEquals(nextDue, repository.save(next.copy(rating = "Hard", fsrsRating = FsrsRating.HARD)))
                assertEquals(1, db.reviewDao().historyForCard(1, -1).size)
            } finally {
                db.close()
            }
            val reopened = openDatabase()
            try {
                val repository = ReviewRepository(reopened)
                assertEquals(nextDue, repository.dueDates(1, cards)[-1L])
                assertNull(repository.dueDates(2, cards)[-1L])
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
