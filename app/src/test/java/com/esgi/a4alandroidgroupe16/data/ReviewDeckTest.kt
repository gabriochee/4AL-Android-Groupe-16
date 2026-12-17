package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.CardEntity
import com.esgi.a4alandroidgroupe16.data.local.CardMediaEntity
import com.esgi.a4alandroidgroupe16.data.local.CardSide
import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType
import com.esgi.a4alandroidgroupe16.data.local.MediaType
import com.esgi.a4alandroidgroupe16.data.local.ReviewCard
import com.esgi.a4alandroidgroupe16.ui.review.ReviewRating
import org.junit.Assert.*
import org.junit.Test

class ReviewDeckTest {
    private val now = 12 * 60 * 60 * 1_000L
    private val classic = DeckEntity(id = 2, userId = 1, name = "Capitales")
    private val card = CardEntity(id = 1, deckId = 2, frontText = "Capitale du Japon ?", backText = "Tokyo")
    private val first = CardWithMedia(card, reviewDueAt = null, media = emptyList())

    @Test
    fun reviewUsesTheLanguageSavedOnTheDeck() {
        val english = classic.copy(type = DeckType.LANGUAGE, targetLanguage = "en")
        val french = english.copy(targetLanguage = "fr")

        assertEquals(DeckLanguage.English, dictionaryLanguage(english))
        assertEquals(DeckLanguage.French, dictionaryLanguage(french))
    }

    @Test
    fun classicDecksAndUnsupportedLanguagesKeepPlainCards() {
        val missing = classic.copy(type = DeckType.LANGUAGE)
        val unsupported = missing.copy(targetLanguage = "unknown")
        val decks = listOf(classic, classic.copy(targetLanguage = "en"), missing, unsupported)

        for (deck in decks) {
            val review = textReviewDeck(deck, listOf(first))
            assertNull(dictionaryLanguage(review.cards.first().deck))
            assertEquals(1, review.cardsToReview(now).size)
        }
    }

    @Test
    fun sessionIncludesNewAndDueCardsButCountsThemSeparately() {
        val due = first.copy(card = card.copy(id = 2), reviewDueAt = now)
        val later = first.copy(card = card.copy(id = 3), reviewDueAt = now + 1)
        val deck = textReviewDeck(classic, listOf(first, due, later))

        assertEquals(1, deck.newCount)
        assertEquals(1, deck.dueCount(now))
        assertEquals(listOf(1L, 2L), deck.cardsToReview(now).map { it.cardId })
        assertEquals(ReviewCard(card.id, card.frontText, card.backText, null, classic), deck.cards.first())
    }

    @Test
    fun reopeningDeckUsesTheLastReviewEvenWhenCardStillHasDefaultValues() {
        val answer = ReviewAnswer(
            sessionId = "session", position = 0, userId = 1, cardId = card.id,
            rating = "Good", fsrsRating = ReviewRating.Good.fsrsRating, reviewedAt = now
        )
        val saved = ReviewScheduler().schedule(null, answer)
        val deck = textReviewDeck(classic, listOf(first.copy(reviewDueAt = saved.dueAt)))

        assertEquals(0, deck.newCount)
        assertEquals(0, deck.dueCount(now))
        assertTrue(deck.cardsToReview(now).isEmpty())
        assertEquals(card.id, deck.cardsToReview(saved.dueAt).single().cardId)
    }

    @Test
    fun dailySessionCountsCardsWithTextOrMediaOnBothSides() {
        val english = classic.copy(id = 3, type = DeckType.LANGUAGE, targetLanguage = "en")
        val french = english.copy(id = 4, targetLanguage = "fr")
        val later = classic.copy(id = 5)
        val incomplete = classic.copy(id = 6)
        val mediaFront = CardMediaEntity(10, 7, CardSide.FRONT, MediaType.IMAGE, "file:///front.jpg")
        val mediaBack = CardMediaEntity(11, 7, CardSide.BACK, MediaType.AUDIO, "file:///back.mp3")
        val reviews = ReviewDeck(listOf(
            ReviewCard(1, "Japon", "Tokyo", null, classic),
            ReviewCard(2, "Italie", "Rome", now, classic),
            ReviewCard(3, "chat", "conversation", now, english),
            ReviewCard(4, "chat", "cat", null, french),
            ReviewCard(5, "Portugal", "Lisbonne", now + 1, later),
            ReviewCard(6, "Espagne", " ", null, incomplete),
            ReviewCard(7, "", "", now, classic, listOf(mediaFront, mediaBack)),
        ))

        val cards = reviews.cardsToReview(now)
        assertEquals(listOf(1L, 2L, 3L, 4L, 7L), cards.map { it.cardId })
        assertEquals(3, countDecks(cards))
        assertEquals(listOf(mediaFront, mediaBack), cards.last().media)
        assertNull(dictionaryLanguage(cards[0].deck))
        assertEquals(DeckLanguage.English, dictionaryLanguage(cards[2].deck))
        assertEquals(DeckLanguage.French, dictionaryLanguage(cards[3].deck))
    }

    @Test
    fun dailyCountersReturnToZeroAfterTheLastReview() {
        val saved = ReviewCard(1, "Japon", "Tokyo", now + 1, classic)
        val cards = ReviewDeck(listOf(saved)).cardsToReview(now)

        assertTrue(cards.isEmpty())
        assertEquals(0, countDecks(cards))
        assertEquals(0, countDecks(emptyList()))
    }

    @Test
    fun incompleteCardsWithoutMediaOnTheMissingSideAreSkipped() {
        val missingFront = first.copy(card = card.copy(frontText = " "))
        val missingBack = first.copy(card = card.copy(id = 2, backText = ""))
        val deck = textReviewDeck(classic, listOf(missingFront, missingBack))

        assertEquals(0, deck.newCount)
        assertTrue(deck.cardsToReview(now).isEmpty())
    }
}
