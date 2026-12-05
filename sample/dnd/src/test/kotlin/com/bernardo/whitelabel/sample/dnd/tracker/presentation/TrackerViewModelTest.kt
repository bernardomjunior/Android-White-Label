package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.character.presentation.FakeCharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntry
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combat
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeCombatRepository(var stored: Combat = Combat()) : CombatRepository {
    val saves = mutableListOf<Combat>()
    override suspend fun load(): Combat = stored
    override suspend fun save(combat: Combat) {
        saves += combat
        stored = combat
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TrackerViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val goblin = PreviewMonsters.goblin
    private val goblinEntry = EncounterEntry(goblin.index, goblin.name, goblin.challengeRating, goblin.xp, count = 1)

    private fun viewModel(
        repository: CombatRepository = FakeCombatRepository(),
        monsters: FakeMonsterRepository = FakeMonsterRepository(),
        characters: FakeCharacterRepository = FakeCharacterRepository(),
        roll: () -> Int = { 10 },
    ) = TrackerViewModel(repository, monsters, characters, roll)

    @Test
    fun readsTheSavedFightOnStart() = runTest(dispatcher) {
        val saved = Combat().add(
            com.bernardo.whitelabel.sample.dnd.tracker.domain.Combatant(0, "Saved", CombatantKind.Monster, 5, 5, 3, 0, null),
        )
        val viewModel = viewModel(FakeCombatRepository(saved))
        assertFalse(viewModel.state.value.isLoaded)

        advanceUntilIdle()

        assertTrue(viewModel.state.value.isLoaded)
        assertEquals(saved, viewModel.state.value.combat)
    }

    @Test
    fun addingAnEncounterMakesANumberedCopyOfEachMonsterWithItsStats() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddEncounter(listOf(goblinEntry.copy(count = 2))))
        assertEquals(listOf("Goblin"), viewModel.state.value.loading)
        advanceUntilIdle()

        val combatants = viewModel.state.value.combat.combatants
        assertEquals(listOf("Goblin 1", "Goblin 2"), combatants.map { it.name })
        assertEquals(listOf(7, 7), combatants.map { it.maxHitPoints })
        // Dexterity 14 is a +2 modifier; the goblin's armor class is 15.
        assertEquals(listOf(2, 2), combatants.map { it.dexModifier })
        assertEquals(listOf(15, 15), combatants.map { it.armorClass })
        assertEquals(listOf(CombatantKind.Monster, CombatantKind.Monster), combatants.map { it.kind })
        assertEquals(emptyList(), viewModel.state.value.loading)
    }

    @Test
    fun addingTheSameMonsterAgainContinuesTheNumbers() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        assertEquals(listOf("Goblin", "Goblin 2"), viewModel.state.value.combat.combatants.map { it.name })
    }

    @Test
    fun aFailedLoadShowsTheErrorAndAddsNobody() = runTest(dispatcher) {
        val monsters = FakeMonsterRepository(detailResults = listOf(DataResult.Failure(DataError.Network)))
        val viewModel = viewModel(monsters = monsters)
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        assertEquals(DataError.Network, viewModel.state.value.error)
        assertEquals(emptyList(), viewModel.state.value.combat.combatants)
        assertEquals(emptyList(), viewModel.state.value.loading)

        viewModel.onAction(TrackerAction.DismissError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun aSavedCharacterJoinsWithItsHitPointsDexterityAndArmorClass() = runTest(dispatcher) {
        val elara = PreviewCharacters.elara.copy(id = 1)
        val viewModel = viewModel(characters = FakeCharacterRepository(listOf(elara)))
        advanceUntilIdle()
        assertEquals(listOf(elara), viewModel.state.value.characters)

        viewModel.onAction(TrackerAction.AddCharacter(1))
        advanceUntilIdle()

        val added = viewModel.state.value.combat.combatants.single()
        assertEquals(elara.name, added.name)
        assertEquals(CombatantKind.Character, added.kind)
        assertEquals(elara.maxHitPoints, added.maxHitPoints)
        assertEquals(elara.maxHitPoints, added.hitPoints)
        assertEquals(elara.armorClass, added.armorClass)
    }

    @Test
    fun anUnknownCharacterAddsNobody() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddCharacter(99))
        advanceUntilIdle()

        assertEquals(emptyList(), viewModel.state.value.combat.combatants)
    }

    @Test
    fun startingRollsTheMissingInitiativesAndGivesTheFirstTurn() = runTest(dispatcher) {
        val viewModel = viewModel(roll = { 12 })
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.Start)
        advanceUntilIdle()

        val combat = viewModel.state.value.combat
        assertTrue(combat.started)
        // d20 12 plus the goblin's +2 Dexterity.
        assertEquals(14, combat.combatants.single().initiative)
        assertEquals("Goblin", combat.active?.name)
    }

    @Test
    fun damageHealingConditionsAndTurnsChangeTheFight() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.AddEncounter(listOf(goblinEntry.copy(count = 2))))
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.Start)
        advanceUntilIdle()
        val first = viewModel.state.value.combat.active!!.id

        viewModel.onAction(TrackerAction.Damage(first, 3))
        viewModel.onAction(TrackerAction.ToggleCondition(first, CombatCondition.Prone))
        viewModel.onAction(TrackerAction.NextTurn)
        advanceUntilIdle()

        val combat = viewModel.state.value.combat
        assertEquals(4, combat.combatants.first { it.id == first }.hitPoints)
        assertEquals(setOf(CombatCondition.Prone), combat.combatants.first { it.id == first }.conditions)
        assertTrue(combat.active!!.id != first)

        viewModel.onAction(TrackerAction.Heal(first, 99))
        viewModel.onAction(TrackerAction.SetInitiative(first, 1))
        viewModel.onAction(TrackerAction.Remove(combat.active!!.id))
        advanceUntilIdle()
        assertEquals(7, viewModel.state.value.combat.combatants.single().hitPoints)
        assertEquals(1, viewModel.state.value.combat.combatants.single().initiative)

        viewModel.onAction(TrackerAction.End)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.combat.started)

        viewModel.onAction(TrackerAction.Clear)
        advanceUntilIdle()
        assertEquals(Combat(), viewModel.state.value.combat)
    }

    @Test
    fun everyChangeIsSavedAndTheLastSaveIsTheCurrentFight() = runTest(dispatcher) {
        val repository = FakeCombatRepository()
        val viewModel = viewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(TrackerAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(TrackerAction.Damage(1, 2))
        advanceUntilIdle()

        assertEquals(2, repository.saves.size)
        assertEquals(viewModel.state.value.combat, repository.stored)
    }

    @Test
    fun changesMadeBeforeTheSavedFightLoadedAreAppliedToIt() = runTest(dispatcher) {
        val saved = Combat().add(
            com.bernardo.whitelabel.sample.dnd.tracker.domain.Combatant(0, "Saved", CombatantKind.Monster, 5, 5, 3, 0, null),
        )
        val viewModel = viewModel(FakeCombatRepository(saved))

        // Sent at once, before the first read finished.
        viewModel.onAction(TrackerAction.Damage(1, 2))
        advanceUntilIdle()

        assertEquals(3, viewModel.state.value.combat.combatants.single().hitPoints)
    }
}
