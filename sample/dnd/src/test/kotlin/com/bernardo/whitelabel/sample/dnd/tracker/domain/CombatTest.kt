package com.bernardo.whitelabel.sample.dnd.tracker.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CombatTest {

    private fun creature(
        name: String,
        initiative: Int?,
        dex: Int = 0,
        hp: Int = 10,
        kind: CombatantKind = CombatantKind.Monster,
    ) = Combatant(0, name, kind, maxHitPoints = 10, hitPoints = hp, initiative = initiative, dexModifier = dex, armorClass = 12)

    private fun combatOf(vararg creatures: Combatant): Combat = creatures.fold(Combat()) { combat, c -> combat.add(c) }

    private fun Combat.names() = order.map { it.name }

    private fun Combat.idOf(name: String) = combatants.first { it.name == name }.id

    @Test
    fun addingGivesEachCreatureItsOwnId() {
        val combat = combatOf(creature("A", 1), creature("B", 2))

        assertEquals(listOf(1, 2), combat.combatants.map { it.id })
        assertEquals(3, combat.nextId)
    }

    @Test
    fun theOrderIsHighestInitiativeFirst() {
        val combat = combatOf(creature("Low", 5), creature("High", 18), creature("Mid", 12))

        assertEquals(listOf("High", "Mid", "Low"), combat.names())
    }

    @Test
    fun tiesGoToTheHigherDexterityThenToWhoWasAddedFirst() {
        val combat = combatOf(
            creature("First", 10, dex = 1),
            creature("Quick", 10, dex = 3),
            creature("Second", 10, dex = 1),
        )

        assertEquals(listOf("Quick", "First", "Second"), combat.names())
    }

    @Test
    fun noInitiativeGoesLast() {
        val combat = combatOf(creature("Unrolled", null), creature("Rolled", -2))

        assertEquals(listOf("Rolled", "Unrolled"), combat.names())
    }

    @Test
    fun rollingFillsInOnlyTheMissingInitiativesWithTheDexterityBonus() {
        val combat = combatOf(creature("Set", 7), creature("Missing", null, dex = 2))

        val rolled = combat.rollMissingInitiatives { 15 }

        assertEquals(7, rolled.combatants.first { it.name == "Set" }.initiative)
        assertEquals(17, rolled.combatants.first { it.name == "Missing" }.initiative)
    }

    @Test
    fun damageAndHealingStayBetweenZeroAndTheMaximum() {
        val combat = combatOf(creature("A", 1, hp = 6))
        val id = combat.idOf("A")

        assertEquals(1, combat.damage(id, 5).combatants.single().hitPoints)
        assertEquals(0, combat.damage(id, 50).combatants.single().hitPoints)
        assertEquals(10, combat.heal(id, 50).combatants.single().hitPoints)
        assertEquals(6, combat.damage(id, -3).combatants.single().hitPoints)
        assertEquals(6, combat.heal(id, -3).combatants.single().hitPoints)
        assertTrue(combat.damage(id, 6).combatants.single().isDefeated)
    }

    @Test
    fun addingClampsHitPointsToTheMaximum() {
        val combat = combatOf(creature("A", 1, hp = 99))

        assertEquals(10, combat.combatants.single().hitPoints)
    }

    @Test
    fun conditionsToggleOnAndOff() {
        val combat = combatOf(creature("A", 1))
        val id = combat.idOf("A")

        val poisoned = combat.toggleCondition(id, CombatCondition.Poisoned).toggleCondition(id, CombatCondition.Prone)
        assertEquals(setOf(CombatCondition.Poisoned, CombatCondition.Prone), poisoned.combatants.single().conditions)

        val cured = poisoned.toggleCondition(id, CombatCondition.Poisoned)
        assertEquals(setOf(CombatCondition.Prone), cured.combatants.single().conditions)
    }

    @Test
    fun startingGivesTheFirstTurnToTheHighestInitiative() {
        val combat = combatOf(creature("Slow", 3), creature("Fast", 19)).start()

        assertTrue(combat.started)
        assertEquals(1, combat.round)
        assertEquals("Fast", combat.active?.name)
    }

    @Test
    fun startingWithNoCombatantsDoesNothing() {
        assertEquals(Combat(), Combat().start())
    }

    @Test
    fun turnsGoAroundAndAddOneRoundAfterTheLast() {
        var combat = combatOf(creature("A", 20), creature("B", 10), creature("C", 5)).start()

        combat = combat.nextTurn()
        assertEquals("B" to 1, combat.active?.name to combat.round)
        combat = combat.nextTurn()
        assertEquals("C" to 1, combat.active?.name to combat.round)
        combat = combat.nextTurn()
        assertEquals("A" to 2, combat.active?.name to combat.round)
    }

    @Test
    fun nextTurnDoesNothingBeforeTheFightStarts() {
        val combat = combatOf(creature("A", 20), creature("B", 10))

        assertEquals(combat, combat.nextTurn())
    }

    @Test
    fun defeatedMonstersAreSkippedButCharactersAtZeroAreNot() {
        var combat = combatOf(
            creature("Hero", 20, kind = CombatantKind.Character, hp = 0),
            creature("Dead goblin", 15, hp = 0),
            creature("Ogre", 10),
        ).start()

        assertEquals("Hero", combat.active?.name)
        combat = combat.nextTurn()
        assertEquals("Ogre", combat.active?.name)
        combat = combat.nextTurn()
        assertEquals("Hero", combat.active?.name)
        assertEquals(2, combat.round)
    }

    @Test
    fun whenEveryoneIsADefeatedMonsterTheTurnStillMovesOn() {
        val combat = combatOf(creature("A", 20, hp = 0), creature("B", 10, hp = 0)).start()

        val next = combat.nextTurn()

        assertEquals("B", next.active?.name)
        assertEquals(1, next.round)
    }

    @Test
    fun removingTheActiveCreaturePassesTheTurnToTheNextOne() {
        val combat = combatOf(creature("A", 20), creature("B", 10), creature("C", 5)).start()

        val afterA = combat.remove(combat.idOf("A"))
        assertEquals("B", afterA.active?.name)

        val afterC = combat.nextTurn().nextTurn().let { it.remove(it.idOf("C")) }
        assertEquals("A", afterC.active?.name)
    }

    @Test
    fun removingSomeoneElseKeepsTheActiveTurn() {
        val combat = combatOf(creature("A", 20), creature("B", 10)).start()

        assertEquals("A", combat.remove(combat.idOf("B")).active?.name)
    }

    @Test
    fun removingTheLastCreatureLeavesNoActiveTurn() {
        val combat = combatOf(creature("A", 20)).start()

        assertNull(combat.remove(combat.idOf("A")).activeId)
    }

    @Test
    fun endingKeepsTheCreaturesAndClearingRemovesThem() {
        val combat = combatOf(creature("A", 20), creature("B", 10)).start().nextTurn().nextTurn()

        val ended = combat.end()
        assertEquals(false, ended.started)
        assertEquals(1, ended.round)
        assertNull(ended.activeId)
        assertEquals(2, ended.combatants.size)

        assertEquals(Combat(), combat.clear())
    }

    @Test
    fun namesAreNumberedOnlyWhenNeeded() {
        assertEquals(listOf("Goblin"), numberedNames("Goblin", emptyList(), 1))
        assertEquals(listOf("Goblin 1", "Goblin 2", "Goblin 3"), numberedNames("Goblin", emptyList(), 3))
        assertEquals(listOf("Goblin 2"), numberedNames("Goblin", listOf("Goblin"), 1))
        assertEquals(listOf("Goblin 4", "Goblin 5"), numberedNames("Goblin", listOf("Goblin 1", "Goblin 3", "Ogre"), 2))
        assertEquals(listOf("Goblin"), numberedNames("Goblin", listOf("Goblin Chief"), 1))
        assertEquals(emptyList(), numberedNames("Goblin", emptyList(), 0))
    }
}
