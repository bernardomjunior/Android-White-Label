package com.bernardo.whitelabel.sample.dnd.bestiary.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import kotlin.test.Test
import kotlin.test.assertEquals

class ChallengeRatingTest {

    @Test
    fun fractionsAreWrittenAsPlayersWriteThem() {
        assertEquals("0", formatChallengeRating(0.0))
        assertEquals("1/8", formatChallengeRating(0.125))
        assertEquals("1/4", formatChallengeRating(0.25))
        assertEquals("1/2", formatChallengeRating(0.5))
        assertEquals("1", formatChallengeRating(1.0))
        assertEquals("30", formatChallengeRating(30.0))
    }

    @Test
    fun everyChallengeRatingIsListedInOrder() {
        assertEquals(34, ChallengeRatings.size)
        assertEquals(ChallengeRatings.sorted(), ChallengeRatings)
    }

    @Test
    fun abilityModifierRoundsDown() {
        assertEquals(-5, abilityModifier(1))
        assertEquals(-1, abilityModifier(8))
        assertEquals(-1, abilityModifier(9))
        assertEquals(0, abilityModifier(10))
        assertEquals(3, abilityModifier(17))
        assertEquals("+3", formatModifier(3))
        assertEquals("+0", formatModifier(0))
        assertEquals("-1", formatModifier(-1))
    }
}
