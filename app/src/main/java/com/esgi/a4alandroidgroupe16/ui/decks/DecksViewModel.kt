package com.esgi.a4alandroidgroupe16.ui.decks

import android.app.Application
import android.content.Intent
import android.database.sqlite.SQLiteException
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.CardEntity
import com.esgi.a4alandroidgroupe16.data.local.CardMediaEntity
import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface DeckLibraryState {
    data object Loading : DeckLibraryState
    data class Ready(val decks: List<DeckEntity>) : DeckLibraryState
    data object Error : DeckLibraryState
}

sealed interface DeckDetailsState {
    data object Loading : DeckDetailsState
    data class Ready(val deck: DeckEntity?, val cards: List<CardWithMedia>) : DeckDetailsState
    data object Error : DeckDetailsState
}

sealed interface CardEditorState {
    data object Loading : CardEditorState
    data class Ready(val card: CardWithMedia?) : CardEditorState
    data object Error : CardEditorState
}

class DecksViewModel @JvmOverloads constructor(
    application: Application,
    private val database: AppDatabase = AppDatabase.getInstance(application),
) : AndroidViewModel(application) {
    private val dao = database.flashcardDao()

    private val _processing = MutableStateFlow(false)
    val processing: StateFlow<Boolean> = _processing.asStateFlow()

    private val _operationError = MutableStateFlow(false)
    val operationError: StateFlow<Boolean> = _operationError.asStateFlow()

    fun observeDecks(userId: Long) = dao.observeDecks(userId)
        .map<List<DeckEntity>, DeckLibraryState> { DeckLibraryState.Ready(it) }
        .catch { emit(DeckLibraryState.Error) }

    fun observeDeck(deckId: Long, userId: Long) = combine<DeckEntity?, List<CardWithMedia>, DeckDetailsState>(
        dao.observeDeck(deckId, userId),
        dao.observeCards(deckId, userId),
    ) { deck, cards ->
        DeckDetailsState.Ready(deck, cards)
    }.catch {
        emit(DeckDetailsState.Error)
    }

    fun observeCard(cardId: Long, userId: Long) = dao.observeCard(cardId, userId)
        .map<CardWithMedia?, CardEditorState> { CardEditorState.Ready(it) }
        .catch { emit(CardEditorState.Error) }

    fun saveDeck(
        userId: Long,
        deckId: Long?,
        name: String,
        type: DeckType,
        language: String,
        createdAt: Long?,
        onSaved: () -> Unit,
    ) {
        if (_processing.value) return
        _processing.value = true
        _operationError.value = false
        viewModelScope.launch {
            try {
                val deck = DeckEntity(
                    id = deckId ?: 0,
                    userId = userId,
                    name = name.trim(),
                    type = type,
                    targetLanguage = language.trim().takeIf { type == DeckType.LANGUAGE },
                    createdAt = createdAt ?: System.currentTimeMillis(),
                )
                if (deckId == null) dao.insertDeck(deck) else dao.updateDeck(deck)
                onSaved()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _operationError.value = true
            } finally {
                _processing.value = false
            }
        }
    }

    fun deleteDeck(deckId: Long, userId: Long, onDeleted: () -> Unit) {
        if (_processing.value) return
        _processing.value = true
        _operationError.value = false
        viewModelScope.launch {
            try {
                dao.deleteDeck(deckId, userId)
                onDeleted()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _operationError.value = true
            } finally {
                _processing.value = false
            }
        }
    }

    fun deleteCard(cardId: Long, userId: Long, onDeleted: () -> Unit) {
        if (_processing.value) return
        _processing.value = true
        _operationError.value = false
        viewModelScope.launch {
            try {
                val mediaUris = database.withTransaction {
                    val uris = dao.mediaUrisForCard(cardId, userId)
                    check(dao.deleteCardForUser(cardId, userId) == 1)
                    uris
                }
                releaseUnusedMediaPermissions(mediaUris)
                onDeleted()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _operationError.value = true
            } finally {
                _processing.value = false
            }
        }
    }

    fun saveCard(
        userId: Long,
        existingCard: CardEntity?,
        deckId: Long,
        frontText: String,
        backText: String,
        media: List<CardMediaEntity>,
        onSaved: () -> Unit,
    ) {
        if (_processing.value) return
        _processing.value = true
        _operationError.value = false
        viewModelScope.launch {
            try {
                database.withTransaction {
                    requireNotNull(dao.findDeck(deckId, userId))
                    require(existingCard == null || existingCard.deckId == deckId)
                    val card = existingCard?.copy(
                        deckId = deckId,
                        frontText = frontText.trim(),
                        backText = backText.trim(),
                    ) ?: CardEntity(
                        deckId = deckId,
                        frontText = frontText.trim(),
                        backText = backText.trim(),
                    )
                    val savedCardId = if (existingCard == null) {
                        dao.insertCard(card)
                    } else {
                        dao.updateCard(card)
                        dao.deleteMediaForCard(card.id)
                        card.id
                    }
                    media.forEachIndexed { index, item ->
                        dao.insertMedia(
                            item.copy(
                                id = 0,
                                cardId = savedCardId,
                                position = index,
                            )
                        )
                    }
                }
                onSaved()
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                _operationError.value = true
            } finally {
                _processing.value = false
            }
        }
    }

    private suspend fun releaseUnusedMediaPermissions(uris: List<String>) {
        for (uri in uris.distinct()) {
            val isReferenced = try {
                dao.isMediaUriReferenced(uri)
            } catch (exception: SQLiteException) {
                Log.e(TAG, "Could not check whether a media URI is still in use", exception)
                continue
            }
            if (isReferenced || Uri.parse(uri).scheme != "content") continue

            try {
                getApplication<Application>().contentResolver.releasePersistableUriPermission(
                    Uri.parse(uri),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (exception: SecurityException) {
                Log.w(TAG, "Could not release a deleted card's media permission", exception)
            }
        }
    }

    private companion object {
        const val TAG = "DecksViewModel"
    }
}
