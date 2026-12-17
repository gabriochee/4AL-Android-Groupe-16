package com.esgi.a4alandroidgroupe16.ui.decks

import android.app.Application
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.esgi.a4alandroidgroupe16.data.local.AppDatabase
import com.esgi.a4alandroidgroupe16.data.local.CardEntity
import com.esgi.a4alandroidgroupe16.data.local.CardMediaEntity
import com.esgi.a4alandroidgroupe16.data.local.CardSide
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType
import com.esgi.a4alandroidgroupe16.data.local.MediaType
import com.esgi.a4alandroidgroupe16.data.local.UserEntity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DecksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var application: Application
    private lateinit var database: AppDatabase
    private lateinit var viewModel: DecksViewModel

    @Before
    fun setUp() {
        application = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(application, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        viewModel = DecksViewModel(application, database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun observeMethodsReturnDecksAndCardsFromRoom() = runBlocking {
        val userId = insertUser("observe@example.test")
        val deckId = insertDeck(userId)
        val cardId = database.flashcardDao().insertCard(
            CardEntity(deckId = deckId, frontText = "front", backText = "back")
        )

        val library = viewModel.observeDecks(userId).first() as DeckLibraryState.Ready
        val details = viewModel.observeDeck(deckId, userId).first() as DeckDetailsState.Ready
        val editor = viewModel.observeCard(cardId, userId).first() as CardEditorState.Ready

        assertEquals(deckId, library.decks.single().id)
        assertEquals(deckId, details.deck?.id)
        assertEquals(cardId, details.cards.single().card.id)
        assertEquals(cardId, editor.card?.card?.id)
    }

    @Test
    fun saveDeckCreatesAndUpdatesDeckWithNormalizedFields() = runBlocking {
        val userId = insertUser("deck@example.test")
        val created = CompletableDeferred<Unit>()

        viewModel.saveDeck(
            userId = userId,
            deckId = null,
            name = "  Vocabulaire  ",
            type = DeckType.LANGUAGE,
            language = "  fr  ",
            createdAt = null,
            onSaved = { created.complete(Unit) },
        )
        withTimeout(5_000) { created.await() }
        assertTrue(created.isCompleted)
        assertFalse(viewModel.operationError.value)

        val deck = (viewModel.observeDecks(userId).first() as DeckLibraryState.Ready).decks.single()
        assertEquals("Vocabulaire", deck.name)
        assertEquals("fr", deck.targetLanguage)

        val updated = CompletableDeferred<Unit>()
        viewModel.saveDeck(
            userId = userId,
            deckId = deck.id,
            name = "  Révisions  ",
            type = DeckType.CLASSIC,
            language = "ignored",
            createdAt = deck.createdAt,
            onSaved = { updated.complete(Unit) },
        )
        withTimeout(5_000) { updated.await() }

        val saved = (viewModel.observeDecks(userId).first() as DeckLibraryState.Ready).decks.single()
        assertEquals("Révisions", saved.name)
        assertEquals(DeckType.CLASSIC, saved.type)
        assertNull(saved.targetLanguage)
        assertEquals(deck.createdAt, saved.createdAt)
    }

    @Test
    fun saveDeckReportsDatabaseFailure() = runBlocking {
        viewModel.saveDeck(
            userId = Long.MAX_VALUE,
            deckId = null,
            name = "Invalid",
            type = DeckType.CLASSIC,
            language = "",
            createdAt = null,
            onSaved = {},
        )

        withTimeout(5_000) { viewModel.operationError.first { it } }
        assertFalse(viewModel.processing.value)
    }

    @Test
    fun deleteDeckRemovesDeckAndItsCards() = runBlocking {
        val userId = insertUser("delete-deck@example.test")
        val deckId = insertDeck(userId)
        database.flashcardDao().insertCard(CardEntity(deckId = deckId))
        val deleted = CompletableDeferred<Unit>()

        viewModel.deleteDeck(deckId, userId) { deleted.complete(Unit) }
        withTimeout(5_000) { deleted.await() }

        assertNull(database.flashcardDao().findDeck(deckId, userId))
        assertTrue(database.flashcardDao().observeCards(deckId, userId).first().isEmpty())
    }

    @Test
    fun saveCardCreatesAndUpdatesCardAndReplacesMedia() = runBlocking {
        val userId = insertUser("save-card@example.test")
        val deckId = insertDeck(userId)
        val firstMedia = media("https://example.test/first")
        val created = CompletableDeferred<Unit>()

        viewModel.saveCard(
            userId = userId,
            existingCard = null,
            deckId = deckId,
            frontText = "  Recto  ",
            backText = "  Verso  ",
            media = listOf(firstMedia),
            onSaved = { created.complete(Unit) },
        )
        withTimeout(5_000) { created.await() }

        val initial = database.flashcardDao().observeCards(deckId, userId).first().single()
        assertEquals("Recto", initial.card.frontText)
        assertEquals("Verso", initial.card.backText)
        assertEquals(firstMedia.uri, initial.media.single().uri)
        assertEquals(0, initial.media.single().position)

        val secondMedia = media("https://example.test/second", side = CardSide.BACK)
        val updated = CompletableDeferred<Unit>()
        viewModel.saveCard(
            userId = userId,
            existingCard = initial.card,
            deckId = deckId,
            frontText = "Updated front",
            backText = "Updated back",
            media = listOf(secondMedia),
            onSaved = { updated.complete(Unit) },
        )
        withTimeout(5_000) { updated.await() }

        val saved = database.flashcardDao().observeCards(deckId, userId).first().single()
        assertEquals("Updated front", saved.card.frontText)
        assertEquals("Updated back", saved.card.backText)
        assertEquals(secondMedia.uri, saved.media.single().uri)
        assertEquals(CardSide.BACK, saved.media.single().side)
    }

    @Test
    fun saveCardRejectsDeckNotOwnedByUser() = runBlocking {
        val ownerId = insertUser("owner@example.test")
        val otherUserId = insertUser("other@example.test")
        val deckId = insertDeck(ownerId)

        viewModel.saveCard(
            userId = otherUserId,
            existingCard = null,
            deckId = deckId,
            frontText = "front",
            backText = "back",
            media = emptyList(),
            onSaved = {},
        )

        withTimeout(5_000) { viewModel.operationError.first { it } }
        assertTrue(database.flashcardDao().observeCards(deckId, otherUserId).first().isEmpty())
        assertFalse(viewModel.processing.value)
    }

    @Test
    fun deleteCardRemovesOwnedCardAndCascadesItsMedia() = runBlocking {
        val userId = insertUser("delete-card@example.test")
        val deckId = insertDeck(userId)
        val cardId = database.flashcardDao().insertCard(
            CardEntity(deckId = deckId, frontText = "front", backText = "back")
        )
        database.flashcardDao().insertMedia(
            media("https://example.test/image").copy(cardId = cardId, type = MediaType.IMAGE)
        )
        val deleted = CompletableDeferred<Unit>()

        viewModel.deleteCard(cardId, userId) { deleted.complete(Unit) }
        withTimeout(5_000) { deleted.await() }

        assertTrue(database.flashcardDao().observeCards(deckId, userId).first().isEmpty())
        assertFalse(viewModel.operationError.value)
        assertFalse(viewModel.processing.value)
    }

    @Test
    fun deleteCardRejectsCardsOwnedByAnotherUser() = runBlocking {
        val ownerId = insertUser("card-owner@example.test")
        val otherUserId = insertUser("card-other@example.test")
        val deckId = insertDeck(ownerId)
        val cardId = database.flashcardDao().insertCard(
            CardEntity(deckId = deckId, frontText = "private card")
        )

        viewModel.deleteCard(cardId, otherUserId) {}

        withTimeout(5_000) { viewModel.operationError.first { it } }
        assertEquals(cardId, database.flashcardDao().observeCards(deckId, ownerId).first().single().card.id)
        assertFalse(viewModel.processing.value)
    }

    @Test
    fun deleteCardReportsFailureWhenCardDoesNotExist() = runBlocking {
        val userId = insertUser("missing-card@example.test")

        viewModel.deleteCard(Long.MAX_VALUE, userId) {}

        withTimeout(5_000) { viewModel.operationError.first { it } }
        assertFalse(viewModel.processing.value)
    }

    private suspend fun insertUser(email: String): Long =
        database.userDao().insert(UserEntity(email = email, password = "test"))

    private suspend fun insertDeck(userId: Long): Long =
        database.flashcardDao().insertDeck(
            DeckEntity(userId = userId, name = "Test deck")
        )

    private fun media(uri: String, side: CardSide = CardSide.FRONT) = CardMediaEntity(
        cardId = 0,
        side = side,
        type = MediaType.LINK,
        uri = uri,
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
