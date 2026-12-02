package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AbilityScoreRulesTest {

    private fun scores(vararg values: Int): Map<Ability, Int> = Ability.entries.zip(values.toList()).toMap()

    @Test
    fun everyMethodStartsValid() {
        ScoreMethod.entries.forEach { method ->
            assertTrue(AbilityScoreRules.isValid(method, AbilityScoreRules.initialScores(method)), method.name)
        }
        assertEquals(scores(15, 14, 13, 12, 10, 8), AbilityScoreRules.initialScores(ScoreMethod.StandardArray))
        assertEquals(0, AbilityScoreRules.pointsSpent(AbilityScoreRules.initialScores(ScoreMethod.PointBuy)))
    }

    @Test
    fun standardArrayMustUseEachValueOnce() {
        assertTrue(AbilityScoreRules.isValid(ScoreMethod.StandardArray, scores(8, 10, 12, 13, 14, 15)))
        assertFalse(AbilityScoreRules.isValid(ScoreMethod.StandardArray, scores(15, 15, 13, 12, 10, 8)))
        assertFalse(AbilityScoreRules.isValid(ScoreMethod.StandardArray, scores(15, 14, 13, 12, 10)))
    }

    @Test
    fun assigningAStandardValueSwapsWithItsHolder() {
        val start = AbilityScoreRules.initialScores(ScoreMethod.StandardArray)

        val changed = AbilityScoreRules.assignStandard(start, Ability.Intelligence, 15)

        assertEquals(15, changed[Ability.Intelligence])
        assertEquals(12, changed[Ability.Strength])
        assertTrue(AbilityScoreRules.isValid(ScoreMethod.StandardArray, changed))
    }

    @Test
    fun pointBuyCostsFollowTheTableAndTheBudgetIs27() {
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 7, 9), (8..15).map { AbilityScoreRules.pointBuyCost(it) })
        assertNull(AbilityScoreRules.pointBuyCost(7))
        assertNull(AbilityScoreRules.pointBuyCost(16))
        assertEquals(27, AbilityScoreRules.pointsSpent(scores(15, 15, 15, 8, 8, 8)))
        assertTrue(AbilityScoreRules.isValid(ScoreMethod.PointBuy, scores(15, 15, 15, 8, 8, 8)))
        assertFalse(AbilityScoreRules.isValid(ScoreMethod.PointBuy, scores(15, 15, 15, 9, 8, 8)))
    }

    @Test
    fun pointBuyStopsAtFifteenAndAtTheBudget() {
        val atMax = scores(15, 8, 8, 8, 8, 8)
        assertFalse(AbilityScoreRules.canRaise(ScoreMethod.PointBuy, atMax, Ability.Strength))
        assertTrue(AbilityScoreRules.canRaise(ScoreMethod.PointBuy, atMax, Ability.Dexterity))
        assertFalse(AbilityScoreRules.canLower(ScoreMethod.PointBuy, atMax, Ability.Dexterity))

        val spent = scores(15, 15, 15, 8, 8, 8)
        assertFalse(AbilityScoreRules.canRaise(ScoreMethod.PointBuy, spent, Ability.Wisdom))
        assertEquals(spent, AbilityScoreRules.adjust(ScoreMethod.PointBuy, spent, Ability.Wisdom, +1))
        assertEquals(14, AbilityScoreRules.adjust(ScoreMethod.PointBuy, spent, Ability.Strength, -1)[Ability.Strength])
    }

    @Test
    fun manualAllowsThreeToEighteen() {
        assertTrue(AbilityScoreRules.isValid(ScoreMethod.Manual, scores(3, 18, 10, 10, 10, 10)))
        assertFalse(AbilityScoreRules.isValid(ScoreMethod.Manual, scores(2, 10, 10, 10, 10, 10)))
        assertFalse(AbilityScoreRules.canRaise(ScoreMethod.Manual, scores(18, 10, 10, 10, 10, 10), Ability.Strength))
    }

    @Test
    fun standardArrayIgnoresRaiseAndLower() {
        val start = AbilityScoreRules.initialScores(ScoreMethod.StandardArray)
        assertFalse(AbilityScoreRules.canRaise(ScoreMethod.StandardArray, start, Ability.Charisma))
        assertEquals(start, AbilityScoreRules.adjust(ScoreMethod.StandardArray, start, Ability.Charisma, +1))
    }
}
