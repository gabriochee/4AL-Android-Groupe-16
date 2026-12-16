package com.esgi.a4alandroidgroupe16.ui.home

import org.junit.Assert.*
import org.junit.Test

class LevelTest {

    @Test
    fun goodAndEasyGiveTwoBonusXp() {
        assertEquals(1, xpForRating("Again"))
        assertEquals(1, xpForRating("Hard"))
        assertEquals(3, xpForRating("Good"))
        assertEquals(3, xpForRating("Easy"))
    }

    @Test
    fun sessionFromTheMockupGives32Xp() {
        // Maquette du bilan : 1 Again, 1 Hard, 7 Good, 3 Easy
        val ratings = listOf("Again", "Hard") + List(7) { "Good" } + List(3) { "Easy" }
        assertEquals(32, ratings.sumOf { xpForRating(it) })
    }

    @Test
    fun gradeChangesAtEachThreshold() {
        assertEquals(Grade.Bronze, levelFor(0).grade)
        assertEquals(Grade.Bronze, levelFor(499).grade)
        assertEquals(Grade.Argent, levelFor(500).grade)
        assertEquals(Grade.Argent, levelFor(1499).grade)
        assertEquals(Grade.Or, levelFor(1500).grade)
    }

    @Test
    fun levelShowsTheNextGradeTarget() {
        val level = levelFor(320)
        assertEquals(500, level.nextGradeXp)
        assertEquals(0.64f, level.progress, 0.001f)
    }

    @Test
    fun barIsFullAtTheHighestGrade() {
        val level = levelFor(2000)
        assertNull(level.nextGradeXp)
        assertEquals(1f, level.progress, 0f)
    }
}
