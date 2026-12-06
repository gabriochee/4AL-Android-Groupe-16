package com.esgi.a4alandroidgroupe16.ui.review

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.ReviewEntity
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ReviewViewModel(application: Application) : AndroidViewModel(application) {
    private val reviewDao = AppDatabase.getInstance(application).reviewDao()
    private var sessionId = ""

    var cardIndex by mutableStateOf(0)
    var showBack by mutableStateOf(false)
    var isSaving by mutableStateOf(false)
    var saveFailed by mutableStateOf(false)

    fun startSession() {
        sessionId = UUID.randomUUID().toString()
        cardIndex = 0
        showBack = false
        saveFailed = false
    }

    fun flipCard() {
        if (!isSaving) showBack = !showBack
    }

    internal fun saveRating(userId: Long, cardId: Long, position: Int, rating: ReviewRating) {
        if (isSaving || !showBack || position != cardIndex) return

        val review = ReviewEntity(
            sessionId = sessionId,
            position = position,
            userId = userId,
            cardId = cardId,
            rating = rating.name,
            reviewedAt = System.currentTimeMillis()
        )
        isSaving = true
        saveFailed = false
        viewModelScope.launch {
            try {
                reviewDao.insert(review)
                cardIndex++
                showBack = false
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                saveFailed = true
            } finally {
                isSaving = false
            }
        }
    }
}
