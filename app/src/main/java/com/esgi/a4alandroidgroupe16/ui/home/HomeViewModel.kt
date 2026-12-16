package com.esgi.a4alandroidgroupe16.ui.home

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.countDecks
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val reviewRepository = ReviewRepository(db)
    private var loadJob: Job? = null

    // Nombre de cartes à revoir aujourd'hui
    var dueCount by mutableStateOf(0)
        private set
    var deckCount by mutableStateOf(0)
        private set
    var loadFailed by mutableStateOf(false)
        private set

    // XP total gagné par l'utilisateur
    var xp by mutableStateOf(0)
        private set

    fun load(userId: Long) {
        loadJob?.cancel()
        loadFailed = false
        loadJob = viewModelScope.launch {
            try {
                val cards = reviewRepository.loadDailyReviews(userId)
                dueCount = cards.size
                deckCount = countDecks(cards)

                // L'XP est recalculé depuis l'historique des révisions :
                // chaque révision n'est enregistrée qu'une fois, donc elle ne rapporte qu'une fois
                val ratings = db.reviewDao().ratingsForUser(userId)
                xp = ratings.sumOf { xpForRating(it) }
            } catch (exception: CancellationException) {
                // L'annulation de la coroutine doit être relancée, ce n'est pas une erreur
                throw exception
            } catch (exception: Exception) {
                loadFailed = true
            }
        }
    }
}
