package com.esgi.a4alandroidgroupe16.ui.progression

// Les badges d'assiduité, avec le nombre de jours d'affilée à atteindre
internal enum class Badge(val days: Int) {
    ThreeDays(3),
    OneWeek(7),
    OneMonth(30);

    // On regarde la plus longue série et pas la série actuelle : un badge gagné reste acquis
    fun isUnlocked(longestStreak: Int): Boolean = longestStreak >= days
}
