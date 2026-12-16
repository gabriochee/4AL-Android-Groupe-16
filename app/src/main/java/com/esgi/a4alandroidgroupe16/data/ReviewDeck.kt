package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia
import com.esgi.a4alandroidgroupe16.data.local.DeckEntity
import com.esgi.a4alandroidgroupe16.data.local.DeckType

internal data class ReviewCard(val id: Long, val front: String, val back: String)

internal class ReviewDeck(
    val name: String,
    val cards: List<ReviewCard>,
    val dueDates: Map<Long, Long?>,
    val targetLanguage: DeckLanguage?,
    val backLanguage: DeckLanguage? = null
) {
    val newCount = cards.count { dueDates[it.id] == null }

    fun dueCount(now: Long): Int {
        return cards.count {
            val date = dueDates[it.id]
            date != null && isDue(date, now)
        }
    }

    fun cardsToReview(now: Long): List<ReviewCard> {
        return cards.filter { isDue(dueDates[it.id], now) }
    }
}

internal fun textReviewDeck(deck: DeckEntity, cards: List<CardWithMedia>): ReviewDeck {
    val textCards = mutableListOf<ReviewCard>()
    val dueDates = mutableMapOf<Long, Long?>()

    for (item in cards) {
        val card = item.card

        if (card.frontText.isNotBlank() && card.backText.isNotBlank()) {
            textCards.add(ReviewCard(card.id, card.frontText, card.backText))
            dueDates[card.id] = item.reviewDueAt
        }

    }
    val language = if (deck.type == DeckType.LANGUAGE) findDeckLanguage(deck.targetLanguage) else null
    return ReviewDeck(deck.name, textCards, dueDates, language)
}
