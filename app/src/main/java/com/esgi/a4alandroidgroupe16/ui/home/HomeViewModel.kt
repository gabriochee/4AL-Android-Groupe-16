package com.esgi.a4alandroidgroupe16.ui.home

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.isDue
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val reviewRepository = ReviewRepository(db)

    // Nombre de cartes à revoir aujourd'hui
    var dueCount by mutableStateOf(0)
        private set

    // XP total gagné par l'utilisateur
    var xp by mutableStateOf(0)
        private set

    fun load(userId: Long, cardIds: List<Long>) {
        viewModelScope.launch {
            try {
                // Une carte est à revoir si elle n'a jamais été révisée ou si sa date FSRS est passée
                val now = System.currentTimeMillis()
                val dueDates = reviewRepository.dueDates(userId, cardIds)
                dueCount = cardIds.count { isDue(dueDates[it], now) }

                // L'XP est recalculé depuis l'historique des révisions :
                // chaque révision n'est enregistrée qu'une fois, donc elle ne rapporte qu'une fois
                val ratings = db.reviewDao().ratingsForUser(userId)
                xp = ratings.sumOf { xpForRating(it) }
            } catch (exception: CancellationException) {
                // L'annulation de la coroutine doit être relancée, ce n'est pas une erreur
                throw exception
            } catch (exception: Exception) {
                // Si la base ne répond pas, on garde les dernières valeurs au lieu de faire planter l'app
            }
        }
    }
}
