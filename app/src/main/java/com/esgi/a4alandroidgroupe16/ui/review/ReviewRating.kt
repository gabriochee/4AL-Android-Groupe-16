package com.esgi.a4alandroidgroupe16.ui.review

import androidx.compose.ui.Alignment
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.geometry.Offset
import com.esgi.a4alandroidgroupe16.R
import one.felsen.fsrskt.fsrs6.FsrsRating
import kotlin.math.abs

internal enum class ReviewRating(
    val label: Int,
    val haloColor: Int,
    val corner: Alignment,
    val fsrsRating: FsrsRating
) {
    Again(R.string.rating_again, R.color.review_halo_again, AbsoluteAlignment.TopLeft, FsrsRating.AGAIN),
    Hard(R.string.rating_hard, R.color.review_halo_hard, AbsoluteAlignment.TopRight, FsrsRating.HARD),
    Good(R.string.rating_good, R.color.review_halo_good, AbsoluteAlignment.BottomLeft, FsrsRating.GOOD),
    Easy(R.string.rating_easy, R.color.review_halo_easy, AbsoluteAlignment.BottomRight, FsrsRating.EASY)
}

internal fun diagonalRating(drag: Offset, minimumAxisDistance: Float): ReviewRating? {
    val horizontal = abs(drag.x)
    val vertical = abs(drag.y)
    val shorter = minOf(horizontal, vertical)
    // Les deux axes doivent participer
    // un mouvement presque droit ne valide rien
    if (shorter < minimumAxisDistance || shorter * 3 < maxOf(horizontal, vertical)) {
        return null
    }
    return if (drag.y < 0) {
        if (drag.x < 0) ReviewRating.Again else ReviewRating.Hard
    } else {
        if (drag.x < 0) ReviewRating.Good else ReviewRating.Easy
    }
}
