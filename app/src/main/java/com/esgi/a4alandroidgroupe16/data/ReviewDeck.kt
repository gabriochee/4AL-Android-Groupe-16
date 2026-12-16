package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType
import com.esgi.a4alandroidgroupe16.data.local.ReviewCard

internal fun dictionaryLanguage(deck: DeckEntity): DeckLanguage? {
    if (deck.type != DeckType.LANGUAGE) return null
    return findDeckLanguage(deck.targetLanguage)
}

internal class ReviewDeck(allCards: List<ReviewCard>) {
    val cards = allCards.filter { it.front.isNotBlank() && it.back.isNotBlank() }
    val newCount = cards.count { it.reviewDueAt == null }

    fun dueCount(now: Long): Int {
        return cards.count {
            val date = it.reviewDueAt
            date != null && isDue(date, now)
        }
    }

    fun cardsToReview(now: Long): List<ReviewCard> {
        return cards.filter { isDue(it.reviewDueAt, now) }
    }
}

internal fun textReviewDeck(deck: DeckEntity, cards: List<CardWithMedia>): ReviewDeck {
    val textCards = mutableListOf<ReviewCard>()
    for (item in cards) {
        val card = item.card
        textCards.add(ReviewCard(card.id, card.frontText, card.backText, item.reviewDueAt, deck))
    }
    return ReviewDeck(textCards)
}

internal fun countDecks(cards: List<ReviewCard>): Int {
    val ids = mutableSetOf<Long>()
    for (card in cards) {
        ids.add(card.deck.id)
    }
    return ids.size
}
