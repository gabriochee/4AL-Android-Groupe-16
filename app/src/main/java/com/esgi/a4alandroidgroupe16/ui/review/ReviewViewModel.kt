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
import com.esgi.a4alandroidgroupe16.data.ReviewCard
import com.esgi.a4alandroidgroupe16.data.ReviewDeck
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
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

    internal var deck by mutableStateOf<ReviewDeck?>(null)
        private set
    internal var sessionCards by mutableStateOf(emptyList<ReviewCard>())
        private set
    private var savedDates by mutableStateOf(emptyMap<Long, Long>())
    var isLoading by mutableStateOf(false)
        private set
    var loadErrorRes by mutableStateOf<Int?>(null)
        private set

    internal fun startSession(userId: Long, deckId: Long) {
        prepareSession(userId, deckId, demo = null)
    }

    internal fun startSession(userId: Long, demo: DemoDeckVariant) {
        prepareSession(userId, deckId = null, demo = demo)
    }

    private suspend fun loadDemoDeck(userId: Long, demo: DemoDeckVariant): ReviewDeck {
        val app = getApplication<Application>()
        val cards = demo.cards.map {
            ReviewCard(it.id, app.getString(it.front), app.getString(it.back))
        }
        val dates = repository.dueDates(userId, cards.map { it.id })
        return ReviewDeck(
            app.getString(R.string.demo_review_title), cards, dates,
            targetLanguage = demo.target,
            backLanguage = demo.backLanguage
        )
    }

    private fun prepareSession(userId: Long, deckId: Long?, demo: DemoDeckVariant?) {
        if (isLoading || isSaving) return
        session = null
        deck = null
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
                val loadedDeck = when {
                    deckId != null -> repository.loadDeck(userId, deckId)
                    demo != null -> loadDemoDeck(userId, demo)
                    else -> null
                }
                if (loadedDeck == null) {
                    loadErrorRes = R.string.deck_missing
                } else {
                    deck = loadedDeck
                    sessionCards = loadedDeck.cardsToReview(System.currentTimeMillis())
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

    internal fun dueDate(cardId: Long): Long? {
        return savedDates[cardId] ?: deck?.dueDates?.get(cardId)
    }

    fun flipCard() {
        if (!isSaving) showBack = !showBack
    }

    internal fun saveRating(userId: Long, position: Int, rating: ReviewRating) {
        val currentSession = session ?: return
        if (isSaving || !showBack || position != cardIndex || position !in sessionCards.indices) return
        val cardId = sessionCards[position].id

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
