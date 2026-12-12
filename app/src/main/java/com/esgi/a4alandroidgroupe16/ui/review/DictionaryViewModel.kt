package com.esgi.a4alandroidgroupe16.ui.review

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.DictionaryRepository
import com.esgi.a4alandroidgroupe16.data.DeckLanguage
import com.esgi.a4alandroidgroupe16.data.local.DictionaryCache
import com.esgi.a4alandroidgroupe16.data.local.DictionaryEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

internal data class DefinitionUiState(
    val word: String,
    val entry: DictionaryEntry? = null,
    val errorMessageRes: Int? = null
)

internal class DictionaryViewModel(application: Application) : AndroidViewModel(application) {
    private val cache = Room.databaseBuilder(application, DictionaryCache::class.java, "dictionary.db").build()
    private val repository = DictionaryRepository(cache.dictionaryDao())
    // Un job est nécessaire pour l'appel API.
    // Un job est un thread asynchrone qui est destructible.
    private var lookupJob: Job? = null

    var definition by mutableStateOf<DefinitionUiState?>(null)
        private set

    fun open(language: DeckLanguage, word: String) {
        // Annuler le job en cours s'il y en a un
        lookupJob?.cancel()

        definition = DefinitionUiState(word)

        lookupJob = viewModelScope.launch {
            try {
                val entry = repository.lookup(language, word)

                definition = if (entry == null) {
                    DefinitionUiState(word, errorMessageRes = R.string.dictionary_not_found)
                } else {
                    DefinitionUiState(word, entry = entry)
                }
            } catch (exception: CancellationException) {
                // Annulation utilisateur
                throw exception
            } catch (exception: Exception) {
                ensureActive()
                definition = DefinitionUiState(word, errorMessageRes = R.string.dictionary_unavailable)
            }
        }
    }

    fun close() {
        lookupJob?.cancel()
        definition = null
    }

    // Clore la connexion à la BDD
    override fun onCleared() {
        cache.close()
    }
}
