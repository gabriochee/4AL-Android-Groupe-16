package com.esgi.a4alandroidgroupe16.ui.progression

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.esgi.a4alandroidgroupe16.data.ReviewRepository
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.ui.home.totalXp
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ProgressionViewModel(application: Application) : AndroidViewModel(application) {
    private val reviewRepository = ReviewRepository(AppDatabase.getInstance(application))

    // XP total gagné par l'utilisateur
    var xp by mutableStateOf(0)
        private set

    // Nombre de jours de révision d'affilée
    var streak by mutableStateOf(0)
        private set

    // Plus longue série jamais faite, pour savoir quels badges sont débloqués
    var longestStreak by mutableStateOf(0)
        private set

    // Nombre de jours révisés cette semaine, pour le défi
    var challengeDays by mutableStateOf(0)
        private set

    fun load(userId: Long) {
        viewModelScope.launch {
            try {
                // Tout est recalculé depuis l'historique des révisions, rien n'est stocké en double
                val reviewsByDay = reviewRepository.getReviewsByDay(userId)
                val today = LocalDate.now()
                xp = totalXp(reviewsByDay)
                streak = currentStreak(reviewsByDay.keys, today)
                longestStreak = longestStreak(reviewsByDay.keys)
                challengeDays = daysReviewedThisWeek(reviewsByDay.keys, today)
            } catch (exception: CancellationException) {
                // L'annulation de la coroutine doit être relancée, ce n'est pas une erreur
                throw exception
            } catch (exception: Exception) {
                // Si la base ne répond pas, on garde les dernières valeurs au lieu de faire planter l'app
            }
        }
    }
}
