package com.esgi.a4alandroidgroupe16.data

import com.esgi.a4alandroidgroupe16.data.local.CardWithMedia

internal data class ReviewCard(val id: Long, val front: String, val back: String)

internal class ReviewDeck(
    val name: String,
    val cards: List<ReviewCard>,
    val dueDates: Map<Long, Long?>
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

internal fun textReviewDeck(name: String, cards: List<CardWithMedia>): ReviewDeck {
    val textCards = mutableListOf<ReviewCard>()
    val dueDates = mutableMapOf<Long, Long?>()

    for (item in cards) {
        val card = item.card

        if (card.frontText.isNotBlank() && card.backText.isNotBlank()) {
            textCards.add(ReviewCard(card.id, card.frontText, card.backText))
            dueDates[card.id] = item.reviewDueAt
        }

    }
    return ReviewDeck(name, textCards, dueDates)
}
