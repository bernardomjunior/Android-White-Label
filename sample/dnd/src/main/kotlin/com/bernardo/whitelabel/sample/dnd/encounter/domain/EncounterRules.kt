package com.bernardo.whitelabel.sample.dnd.encounter.domain

/** How hard an encounter is for a party, from the 5e Dungeon Master's Guide (SRD-compatible rules). */
enum class Difficulty { Trivial, Easy, Medium, Hard, Deadly }

/** The adjusted XP at which an encounter reaches each difficulty, for a whole party. */
data class XpThresholds(val easy: Int, val medium: Int, val hard: Int, val deadly: Int) {
    operator fun plus(other: XpThresholds) = XpThresholds(
        easy = easy + other.easy,
        medium = medium + other.medium,
        hard = hard + other.hard,
        deadly = deadly + other.deadly,
    )

    operator fun times(count: Int) = XpThresholds(easy * count, medium * count, hard * count, deadly * count)
}

/** One kind of monster in an encounter: [count] copies of a monster worth [xp] each. */
data class EncounterEntry(
    val index: String,
    val name: String,
    val challengeRating: Double,
    val xp: Int,
    val count: Int,
)

/** The party: [size] characters who are all at [level]. */
data class Party(val size: Int, val level: Int)

/** The result of [assessEncounter]. */
data class EncounterAssessment(
    /** XP of all the monsters added up, which is what the party shares as a reward. */
    val totalXp: Int,
    /** Number of monsters (every copy counted). */
    val monsterCount: Int,
    /** The multiplier for the number of monsters, already shifted for a small or large party. */
    val multiplier: Double,
    /** [totalXp] times [multiplier]: the number compared with [thresholds]. */
    val adjustedXp: Int,
    val thresholds: XpThresholds,
    val difficulty: Difficulty,
    /** [totalXp] split evenly between the party's characters (rounded down). */
    val xpPerCharacter: Int,
)

object EncounterRules {

    const val MIN_PARTY_SIZE = 1
    const val MAX_PARTY_SIZE = 10
    const val MIN_LEVEL = 1
    const val MAX_LEVEL = 20

    /** XP a single character needs for an easy, medium, hard and deadly encounter, by level (index 0 is level 1). */
    private val thresholdsByLevel = listOf(
        XpThresholds(25, 50, 75, 100),
        XpThresholds(50, 100, 150, 200),
        XpThresholds(75, 150, 225, 400),
        XpThresholds(125, 250, 375, 500),
        XpThresholds(250, 500, 750, 1100),
        XpThresholds(300, 600, 900, 1400),
        XpThresholds(350, 750, 1100, 1700),
        XpThresholds(450, 900, 1400, 2100),
        XpThresholds(550, 1100, 1600, 2400),
        XpThresholds(600, 1200, 1900, 2800),
        XpThresholds(800, 1600, 2400, 3600),
        XpThresholds(1000, 2000, 3000, 4500),
        XpThresholds(1100, 2200, 3400, 5100),
        XpThresholds(1250, 2500, 3800, 5700),
        XpThresholds(1400, 2800, 4300, 6400),
        XpThresholds(1600, 3200, 4800, 7200),
        XpThresholds(2000, 3900, 5900, 8800),
        XpThresholds(2100, 4200, 6300, 9500),
        XpThresholds(2400, 4900, 7300, 10900),
        XpThresholds(2800, 5700, 8500, 12700),
    )

    /** The multipliers for the number of monsters, from the DMG, in order. Position matters (see [multiplier]). */
    private val multiplierSteps = listOf(0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0)

    /** XP thresholds for one character of [level] (out of range levels are brought into 1 to 20). */
    fun thresholds(level: Int): XpThresholds = thresholdsByLevel[level.coerceIn(MIN_LEVEL, MAX_LEVEL) - 1]

    /** XP thresholds for the whole [party]. */
    fun thresholds(party: Party): XpThresholds = thresholds(party.level) * party.size.coerceAtLeast(0)

    /**
     * The multiplier that makes many monsters count for more than their XP sum, because the party's
     * actions are spread thinner. A party of fewer than 3 moves up one step (it is more at risk), a
     * party of 6 or more moves down one step. [monsterCount] of 0 gives 0.
     */
    fun multiplier(monsterCount: Int, partySize: Int): Double {
        if (monsterCount <= 0) return 0.0
        val base = when {
            monsterCount == 1 -> 1
            monsterCount == 2 -> 2
            monsterCount <= 6 -> 3
            monsterCount <= 10 -> 4
            monsterCount <= 14 -> 5
            else -> 6
        }
        val shift = when {
            partySize < 3 -> 1
            partySize >= 6 -> -1
            else -> 0
        }
        return multiplierSteps[(base + shift).coerceIn(0, multiplierSteps.lastIndex)]
    }

    /** The difficulty of an [adjustedXp] against the party's [thresholds]. */
    fun difficulty(adjustedXp: Int, thresholds: XpThresholds): Difficulty = when {
        adjustedXp >= thresholds.deadly -> Difficulty.Deadly
        adjustedXp >= thresholds.hard -> Difficulty.Hard
        adjustedXp >= thresholds.medium -> Difficulty.Medium
        adjustedXp >= thresholds.easy -> Difficulty.Easy
        else -> Difficulty.Trivial
    }
}

/** XP of one monster by challenge rating, from the DMG (the API gives it per monster, but a filter needs it per rating). */
private val xpByChallengeRating: Map<Double, Int> = mapOf(
    0.0 to 10, 0.125 to 25, 0.25 to 50, 0.5 to 100,
    1.0 to 200, 2.0 to 450, 3.0 to 700, 4.0 to 1100, 5.0 to 1800,
    6.0 to 2300, 7.0 to 2900, 8.0 to 3900, 9.0 to 5000, 10.0 to 5900,
    11.0 to 7200, 12.0 to 8400, 13.0 to 10000, 14.0 to 11500, 15.0 to 13000,
    16.0 to 15000, 17.0 to 18000, 18.0 to 20000, 19.0 to 22000, 20.0 to 25000,
    21.0 to 33000, 22.0 to 41000, 23.0 to 50000, 24.0 to 62000, 25.0 to 75000,
    26.0 to 90000, 27.0 to 105000, 28.0 to 120000, 29.0 to 135000, 30.0 to 155000,
)

/** XP of a monster of [challengeRating], or null when it is not a real rating. */
fun xpForChallengeRating(challengeRating: Double): Int? = xpByChallengeRating[challengeRating]

/**
 * The challenge ratings of which one more monster keeps [entries] at [target] or easier for
 * [party] (weaker monsters are included, trivial ones too). The monsters already chosen count, so
 * the answer changes as the encounter grows (the multiplier rises with the number of monsters).
 * Ascending; empty when no rating fits, for example when the encounter is already deadly and
 * [target] is easy.
 */
fun fittingChallengeRatings(party: Party, entries: List<EncounterEntry>, target: Difficulty): List<Double> =
    xpByChallengeRating.entries
        .sortedBy { it.key }
        .filter { (rating, xp) ->
            val extra = EncounterEntry(index = "", name = "", challengeRating = rating, xp = xp, count = 1)
            assessEncounter(party, entries + extra).difficulty <= target
        }
        .map { it.key }

/** Works out the XP, multiplier and difficulty of [entries] for [party]. An encounter with no monsters is trivial. */
fun assessEncounter(party: Party, entries: List<EncounterEntry>): EncounterAssessment {
    val monsterCount = entries.sumOf { it.count }
    val totalXp = entries.sumOf { it.xp * it.count }
    val multiplier = EncounterRules.multiplier(monsterCount, party.size)
    val adjustedXp = (totalXp * multiplier).toInt()
    val thresholds = EncounterRules.thresholds(party)
    return EncounterAssessment(
        totalXp = totalXp,
        monsterCount = monsterCount,
        multiplier = multiplier,
        adjustedXp = adjustedXp,
        thresholds = thresholds,
        difficulty = EncounterRules.difficulty(adjustedXp, thresholds),
        xpPerCharacter = if (party.size > 0) totalXp / party.size else 0,
    )
}
