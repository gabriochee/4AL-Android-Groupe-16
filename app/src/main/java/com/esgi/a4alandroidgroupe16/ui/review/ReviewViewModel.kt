package com.esgi.a4alandroidgroupe16.ui.review

import android.app.Application
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.ReviewAnswer
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.ReviewCard
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ReviewViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ReviewRepository(AppDatabase.getInstance(application))
    private var session: ReviewSession? = null
    internal var summary by mutableStateOf<ReviewSessionSummary?>(null)
        private set
    internal var isDailyReview = false
        private set

    var cardIndex by mutableStateOf(0)
    var showBack by mutableStateOf(false)
    var isSaving by mutableStateOf(false)
    var saveFailed by mutableStateOf(false)

    internal var upcomingCards by mutableStateOf<List<ReviewCard>?>(null)
        private set
    internal var sessionCards by mutableStateOf(emptyList<ReviewCard>())
        private set
    private var savedDates by mutableStateOf(emptyMap<Long, Long>())
    var isLoading by mutableStateOf(false)
        private set
    var loadErrorRes by mutableStateOf<Int?>(null)
        private set

    internal fun startSession(userId: Long, deckId: Long? = null) {
        if (isLoading || isSaving) return
        isDailyReview = deckId == null
        session = null
        upcomingCards = null
        summary = null
        cardIndex = 0
        showBack = false
        saveFailed = false
        loadErrorRes = null
        sessionCards = emptyList()
        savedDates = emptyMap()
        isLoading = true

        viewModelScope.launch {
            try {
                if (deckId == null) {
                    sessionCards = repository.loadDailyReviews(userId)
                    upcomingCards = sessionCards
                } else {
                    val deck = repository.loadDeck(userId, deckId)
                    if (deck == null) {
                        loadErrorRes = R.string.deck_missing
                    } else {
                        sessionCards = deck.cardsToReview(System.currentTimeMillis())
                        upcomingCards = deck.cards
                    }
                }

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
                loadErrorRes = R.string.schedule_load_failed
            } finally {
                isLoading = false
            }
        }
    }

    internal fun dueDate(card: ReviewCard): Long? {
        return savedDates[card.cardId] ?: card.reviewDueAt
    }

    fun flipCard() {
        if (!isSaving) showBack = !showBack
    }

    internal fun saveRating(userId: Long, position: Int, rating: ReviewRating) {
        val currentSession = session ?: return
        if (isSaving || !showBack || position != cardIndex || position !in sessionCards.indices) return
        val cardId = sessionCards[position].cardId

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

                savedDates = savedDates + (cardId to saved.dueAt)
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
