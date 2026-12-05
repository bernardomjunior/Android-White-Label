package com.bernardo.whitelabel.sample.dnd.encounter.domain

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.ChallengeRatings
import kotlin.test.Test
import kotlin.test.assertEquals

class EncounterRulesTest {

    private fun goblins(count: Int) = EncounterEntry("goblin", "Goblin", 0.25, 50, count)

    @Test
    fun thresholdsComeFromTheTableAndAddUpForTheParty() {
        assertEquals(XpThresholds(25, 50, 75, 100), EncounterRules.thresholds(1))
        assertEquals(XpThresholds(2800, 5700, 8500, 12700), EncounterRules.thresholds(20))
        assertEquals(XpThresholds(100, 200, 300, 400), EncounterRules.thresholds(Party(size = 4, level = 1)))
    }

    @Test
    fun levelsOutsideTheTableAreBroughtIn() {
        assertEquals(EncounterRules.thresholds(1), EncounterRules.thresholds(0))
        assertEquals(EncounterRules.thresholds(20), EncounterRules.thresholds(25))
    }

    @Test
    fun multiplierGrowsWithTheNumberOfMonsters() {
        val expected = mapOf(0 to 0.0, 1 to 1.0, 2 to 1.5, 3 to 2.0, 6 to 2.0, 7 to 2.5, 10 to 2.5, 11 to 3.0, 14 to 3.0, 15 to 4.0, 40 to 4.0)
        expected.forEach { (monsters, multiplier) ->
            assertEquals(multiplier, EncounterRules.multiplier(monsters, partySize = 4), "$monsters monsters")
        }
    }

    @Test
    fun smallPartiesMoveTheMultiplierUpAndLargeOnesDown() {
        assertEquals(1.5, EncounterRules.multiplier(1, partySize = 2))
        assertEquals(1.0, EncounterRules.multiplier(1, partySize = 3))
        assertEquals(0.5, EncounterRules.multiplier(1, partySize = 6))
        assertEquals(5.0, EncounterRules.multiplier(15, partySize = 1))
        assertEquals(3.0, EncounterRules.multiplier(15, partySize = 8))
    }

    @Test
    fun difficultyStartsAtEachThreshold() {
        val thresholds = XpThresholds(100, 200, 300, 400)
        assertEquals(Difficulty.Trivial, EncounterRules.difficulty(99, thresholds))
        assertEquals(Difficulty.Easy, EncounterRules.difficulty(100, thresholds))
        assertEquals(Difficulty.Medium, EncounterRules.difficulty(200, thresholds))
        assertEquals(Difficulty.Hard, EncounterRules.difficulty(300, thresholds))
        assertEquals(Difficulty.Deadly, EncounterRules.difficulty(400, thresholds))
    }

    @Test
    fun fourGoblinsAreDeadlyForFourFirstLevelCharacters() {
        val result = assessEncounter(Party(size = 4, level = 1), listOf(goblins(4)))

        assertEquals(200, result.totalXp)
        assertEquals(4, result.monsterCount)
        assertEquals(2.0, result.multiplier)
        assertEquals(400, result.adjustedXp)
        assertEquals(Difficulty.Deadly, result.difficulty)
        assertEquals(50, result.xpPerCharacter)
    }

    @Test
    fun differentMonstersAreCountedTogether() {
        val ogre = EncounterEntry("ogre", "Ogre", 2.0, 450, count = 1)

        val result = assessEncounter(Party(size = 4, level = 3), listOf(goblins(2), ogre))

        assertEquals(550, result.totalXp)
        assertEquals(3, result.monsterCount)
        assertEquals(1100, result.adjustedXp)
        // Level 3: easy 300, medium 600, hard 900, deadly 1600 for four characters.
        assertEquals(Difficulty.Hard, result.difficulty)
    }

    @Test
    fun everyChallengeRatingHasItsXp() {
        assertEquals(10, xpForChallengeRating(0.0))
        assertEquals(25, xpForChallengeRating(0.125))
        assertEquals(450, xpForChallengeRating(2.0))
        assertEquals(155000, xpForChallengeRating(30.0))
        assertEquals(null, xpForChallengeRating(31.0))
        assertEquals(34, ChallengeRatings.count { xpForChallengeRating(it) != null })
    }

    @Test
    fun recommendedRatingsIncludeWeakerMonstersToo() {
        val party = Party(size = 4, level = 1)

        assertEquals(listOf(0.0, 0.125, 0.25, 0.5), fittingChallengeRatings(party, emptyList(), Difficulty.Easy))
        assertEquals(listOf(0.0, 0.125, 0.25, 0.5, 1.0), fittingChallengeRatings(party, emptyList(), Difficulty.Medium))
        // Nothing falls between 200 XP (medium) and 450 XP (deadly) for this party.
        assertEquals(fittingChallengeRatings(party, emptyList(), Difficulty.Medium), fittingChallengeRatings(party, emptyList(), Difficulty.Hard))
        assertEquals(ChallengeRatings, fittingChallengeRatings(party, emptyList(), Difficulty.Deadly))
    }

    @Test
    fun recommendedRatingsCountTheMonstersAlreadyChosen() {
        val party = Party(size = 4, level = 1)
        val chosen = listOf(goblins(1))

        // One more monster makes two (x1.5): 0 gives 90, 0.125 gives 112, 0.25 gives 150, 0.5 gives 225, 1 gives 375.
        assertEquals(listOf(0.0, 0.125, 0.25), fittingChallengeRatings(party, chosen, Difficulty.Easy))
        assertEquals(listOf(0.0, 0.125, 0.25, 0.5), fittingChallengeRatings(party, chosen, Difficulty.Medium))
        assertEquals(listOf(0.0, 0.125, 0.25, 0.5, 1.0), fittingChallengeRatings(party, chosen, Difficulty.Hard))
    }

    @Test
    fun noRatingFitsWhenTheEncounterIsAlreadyTooHard() {
        val party = Party(size = 4, level = 1)

        assertEquals(emptyList(), fittingChallengeRatings(party, listOf(goblins(8)), Difficulty.Easy))
    }

    @Test
    fun anEncounterWithoutMonstersIsTrivial() {
        val result = assessEncounter(Party(size = 4, level = 1), emptyList())

        assertEquals(0, result.totalXp)
        assertEquals(0.0, result.multiplier)
        assertEquals(Difficulty.Trivial, result.difficulty)
    }

    @Test
    fun theSameMonstersAreEasierForABiggerPartyOfTheSameLevel() {
        val small = assessEncounter(Party(size = 2, level = 2), listOf(goblins(3)))
        val large = assessEncounter(Party(size = 6, level = 2), listOf(goblins(3)))

        assertEquals(150, small.totalXp)
        // 150 XP x 2.5 (three monsters, one step up for a party of two) = 375, against 100/200/300/400.
        assertEquals(375, small.adjustedXp)
        assertEquals(Difficulty.Hard, small.difficulty)
        // 150 XP x 1.5 (one step down for a party of six) = 225, against 300/600/900/1200.
        assertEquals(225, large.adjustedXp)
        assertEquals(Difficulty.Trivial, large.difficulty)
    }
}
