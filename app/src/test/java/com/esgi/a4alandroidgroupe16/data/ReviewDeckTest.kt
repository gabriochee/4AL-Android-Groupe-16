package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.CardEntity
import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType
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

        assertEquals(DeckLanguage.English, textReviewDeck(english, listOf(first)).targetLanguage)
        assertEquals(DeckLanguage.French, textReviewDeck(french, listOf(first)).targetLanguage)
    }

    @Test
    fun classicDecksAndUnsupportedLanguagesKeepPlainCards() {
        val missing = classic.copy(type = DeckType.LANGUAGE)
        val unsupported = missing.copy(targetLanguage = "unknown")
        val decks = listOf(classic, classic.copy(targetLanguage = "en"), missing, unsupported)

        for (deck in decks) {
            val review = textReviewDeck(deck, listOf(first))
            assertNull(review.targetLanguage)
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
        assertEquals(listOf(1L, 2L), deck.cardsToReview(now).map { it.id })
        assertEquals(ReviewCard(card.id, card.frontText, card.backText), deck.cards.first())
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
        assertEquals(card.id, deck.cardsToReview(saved.dueAt).single().id)
    }

    @Test
    fun incompleteCardsAreSkippedUntilBothSidesHaveText() {
        val missingFront = first.copy(card = card.copy(frontText = " "))
        val missingBack = first.copy(card = card.copy(id = 2, backText = ""))
        val deck = textReviewDeck(classic, listOf(missingFront, missingBack))

        assertEquals(0, deck.newCount)
        assertTrue(deck.cardsToReview(now).isEmpty())
    }
}
