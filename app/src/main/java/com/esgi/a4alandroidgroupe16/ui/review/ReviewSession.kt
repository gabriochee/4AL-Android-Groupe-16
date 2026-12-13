package com.esgi.a4alandroidgroupe16.ui.review

internal data class ReviewSessionSummary(
    val sessionId: String,
    val reviewedCards: Int,
    val durationSeconds: Long,
    val ratingCounts: Map<ReviewRating, Int>
)

internal class ReviewSession(
    val id: String,
    private val cardCount: Int,
    private val startedAt: Long
) {
    private val savedRatings = mutableMapOf<Int, String>()

    fun recordSavedRating(position: Int, rating: String, answeredAtMillis: Long): ReviewSessionSummary? {
        // Vérification de la validité de la position et s'il n'y a pas de doublons
        if (position < 0 || position >= cardCount || savedRatings.containsKey(position)) return null
        savedRatings[position] = rating
        // On ne lance pas les stats tant que la session n'est pas finie
        if (savedRatings.size < cardCount) return null

        val counts = mutableMapOf<ReviewRating, Int>()

        for (difficulty in ReviewRating.entries) {
            counts[difficulty] = savedRatings.values.count { it == difficulty.name }
        }

        return ReviewSessionSummary(
            sessionId = id,
            reviewedCards = savedRatings.size,
            durationSeconds = (answeredAtMillis - startedAt) / 1000,
            ratingCounts = counts
        )
    }
}
