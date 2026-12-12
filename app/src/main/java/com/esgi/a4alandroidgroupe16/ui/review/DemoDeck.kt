package com.esgi.a4alandroidgroupe16.ui.review

import com.esgi.a4alandroidgroupe16.R
import com.esgi.a4alandroidgroupe16.data.DeckLanguage

internal data class DemoCard(val id: Long, val front: Int, val back: Int)

internal data class DemoDeckVariant(
    val target: DeckLanguage,
    val backLanguage: DeckLanguage,
    val cards: List<DemoCard>
)

internal object DailyPhrasesDeck {
    const val id = "daily_phrases"
    // Chaque sens a ses propres identifiants de carte et donc son propre suivi FSRS.
    val variants = listOf(
        DemoDeckVariant(DeckLanguage.English, DeckLanguage.French, listOf(
            DemoCard(-1L, R.string.demo_first_front, R.string.demo_first_back),
            DemoCard(-2L, R.string.demo_second_front, R.string.demo_second_back)
        )),
        DemoDeckVariant(DeckLanguage.French, DeckLanguage.English, listOf(
            DemoCard(-3L, R.string.demo_first_back, R.string.demo_first_front),
            DemoCard(-4L, R.string.demo_second_back, R.string.demo_second_front)
        ))
    )
}
