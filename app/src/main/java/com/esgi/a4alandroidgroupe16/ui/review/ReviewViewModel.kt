package com.esgi.a4alandroidgroupe16.ui.review

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.isDue
import com.esgi.a4alandroidgroupe16.data.ReviewAnswer
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ReviewViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ReviewRepository(AppDatabase.getInstance(application))
    private var session: ReviewSession? = null
    internal var summary by mutableStateOf<ReviewSessionSummary?>(null)
        private set

    var cardIndex by mutableStateOf(0)
    var showBack by mutableStateOf(false)
    var isSaving by mutableStateOf(false)
    var saveFailed by mutableStateOf(false)

    var sessionCards by mutableStateOf(emptyList<Long>())
        private set
    var dueDates by mutableStateOf(emptyMap<Long, Long?>())
        private set
    var isLoading by mutableStateOf(false)
        private set
    var loadFailed by mutableStateOf(false)
        private set

    internal fun startSession(userId: Long, deck: DemoDeckVariant) {
        if (isLoading || isSaving) return
        session = null
        summary = null
        cardIndex = 0
        showBack = false
        saveFailed = false
        loadFailed = false
        sessionCards = emptyList()
        dueDates = emptyMap()
        isLoading = true

        viewModelScope.launch {
            try {
                val ids = deck.cards.map { it.id }

                dueDates = repository.dueDates(userId, ids)

                val now = System.currentTimeMillis()

                sessionCards = ids.filter { isDue(dueDates[it], now) }

                if (sessionCards.isNotEmpty()) {
                    session = ReviewSession(
                        id = UUID.randomUUID().toString(),
                        cardCount = sessionCards.size,
                        // Plus adapté pour chronométrer
                        startedAt = SystemClock.elapsedRealtime()
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                loadFailed = true
            } finally {
                isLoading = false
            }
        }
    }

    fun flipCard() {
        if (!isSaving) showBack = !showBack
    }

    internal fun saveRating(userId: Long, cardId: Long, position: Int, rating: ReviewRating) {
        val currentSession = session ?: return
        if (isSaving || !showBack || position != cardIndex) return

        val answeredAtMillis = SystemClock.elapsedRealtime()
        val review = ReviewAnswer(
            sessionId = currentSession.id,
            position = position,
            userId = userId,
            cardId = cardId,
            rating = rating.name,
            fsrsRating = rating.fsrsRating,
            reviewedAt = System.currentTimeMillis()
        )

        isSaving = true
        saveFailed = false
        // Sauvegarde asynchrone
        viewModelScope.launch {
            try {
                val saved = repository.save(review)

                dueDates = dueDates + (cardId to saved.dueAt)
                summary = currentSession.recordSavedRating(saved.position, saved.rating, answeredAtMillis)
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
