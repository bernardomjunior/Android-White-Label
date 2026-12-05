package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/** How the six base ability scores are chosen. */
enum class ScoreMethod { StandardArray, PointBuy, Manual }

/**
 * The 5e rules for base ability scores (before racial bonuses). Pure functions over a full map of
 * the six abilities; the builder only ever produces valid maps through them.
 */
object AbilityScoreRules {
    /** The standard array: each value used exactly once. */
    val standardArray: List<Int> = listOf(15, 14, 13, 12, 10, 8)

    const val POINT_BUY_BUDGET = 27
    const val POINT_BUY_MIN = 8
    const val POINT_BUY_MAX = 15
    const val MANUAL_MIN = 3
    const val MANUAL_MAX = 18

    private val pointBuyCosts = mapOf(8 to 0, 9 to 1, 10 to 2, 11 to 3, 12 to 4, 13 to 5, 14 to 7, 15 to 9)

    /** Starting scores for a method: the standard array in order, all 8 for point buy, all 10 for manual. */
    fun initialScores(method: ScoreMethod): Map<Ability, Int> = when (method) {
        ScoreMethod.StandardArray -> Ability.entries.zip(standardArray).toMap()
        ScoreMethod.PointBuy -> Ability.entries.associateWith { POINT_BUY_MIN }
        ScoreMethod.Manual -> Ability.entries.associateWith { 10 }
    }

    /** Point-buy cost of one score, or null if the score cannot be bought (outside 8 to 15). */
    fun pointBuyCost(score: Int): Int? = pointBuyCosts[score]

    /** Points spent on [scores], or null if any score cannot be bought. */
    fun pointsSpent(scores: Map<Ability, Int>): Int? =
        Ability.entries.sumOf { ability -> pointBuyCost(scores[ability] ?: return null) ?: return null }

    fun isValid(method: ScoreMethod, scores: Map<Ability, Int>): Boolean {
        if (!Ability.entries.all { it in scores }) return false
        val values = Ability.entries.map { scores.getValue(it) }
        return when (method) {
            ScoreMethod.StandardArray -> values.sorted() == standardArray.sorted()
            ScoreMethod.PointBuy -> (pointsSpent(scores) ?: return false) <= POINT_BUY_BUDGET
            ScoreMethod.Manual -> values.all { it in MANUAL_MIN..MANUAL_MAX }
        }
    }

    /** Whether [ability] can go up by one (point buy and manual only). */
    fun canRaise(method: ScoreMethod, scores: Map<Ability, Int>, ability: Ability): Boolean =
        method != ScoreMethod.StandardArray && isValid(method, scores.adjust(ability, +1))

    /** Whether [ability] can go down by one (point buy and manual only). */
    fun canLower(method: ScoreMethod, scores: Map<Ability, Int>, ability: Ability): Boolean =
        method != ScoreMethod.StandardArray && isValid(method, scores.adjust(ability, -1))

    /** [scores] with [ability] changed by [delta], if that keeps them valid; otherwise unchanged. */
    fun adjust(method: ScoreMethod, scores: Map<Ability, Int>, ability: Ability, delta: Int): Map<Ability, Int> {
        if (method == ScoreMethod.StandardArray) return scores
        val changed = scores.adjust(ability, delta)
        return if (isValid(method, changed)) changed else scores
    }

    /**
     * Standard array: gives [value] to [ability] and the ability's old value to whichever ability
     * held [value], so the scores stay a permutation of the array.
     */
    fun assignStandard(scores: Map<Ability, Int>, ability: Ability, value: Int): Map<Ability, Int> {
        val old = scores[ability] ?: return scores
        val holder = scores.entries.firstOrNull { it.value == value }?.key ?: return scores
        return scores + mapOf(ability to value, holder to old)
    }

    private fun Map<Ability, Int>.adjust(ability: Ability, delta: Int): Map<Ability, Int> =
        this + (ability to (getValue(ability) + delta))
}
