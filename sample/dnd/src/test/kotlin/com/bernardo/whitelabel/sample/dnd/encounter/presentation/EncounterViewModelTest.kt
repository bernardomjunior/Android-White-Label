package com.bernardo.whitelabel.sample.dnd.encounter.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.Difficulty
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntry
import com.bernardo.whitelabel.sample.dnd.encounter.domain.Party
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
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class EncounterViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val goblin = EncounterEntry("goblin", "Goblin", 0.25, 50, count = 1)

    @Test
    fun startsWithAPartyOfFourFirstLevelCharactersAndNoMonsters() {
        val state = EncounterViewModel(FakeMonsterRepository()).state.value

        assertEquals(Party(size = 4, level = 1), state.party)
        assertEquals(emptyList(), state.entries)
        assertEquals(Difficulty.Trivial, state.assessment.difficulty)
    }

    @Test
    fun partySizeAndLevelStayInsideTheirLimits() {
        val viewModel = EncounterViewModel(FakeMonsterRepository())

        viewModel.onAction(EncounterAction.SetPartySize(0))
        viewModel.onAction(EncounterAction.SetPartyLevel(99))
        assertEquals(Party(size = 1, level = 20), viewModel.state.value.party)

        viewModel.onAction(EncounterAction.SetPartySize(99))
        viewModel.onAction(EncounterAction.SetPartyLevel(-3))
        assertEquals(Party(size = 10, level = 1), viewModel.state.value.party)
    }

    @Test
    fun addingAMonsterLoadsItsXpAndShowsItWhileLoading() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())

        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        assertEquals(listOf("Goblin"), viewModel.state.value.loading)
        advanceUntilIdle()

        assertEquals(emptyList(), viewModel.state.value.loading)
        assertEquals(listOf(goblin), viewModel.state.value.entries)
        assertEquals(50, viewModel.state.value.assessment.totalXp)
    }

    @Test
    fun addingTheSameMonsterAgainAddsACopyWithoutAnotherRequest() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = EncounterViewModel(repository)
        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        assertEquals(listOf(goblin.copy(count = 2)), viewModel.state.value.entries)
        assertEquals(listOf("goblin"), repository.detailCalls)
    }

    @Test
    fun addingTheSameMonsterTwiceWhileItLoadsKeepsBothCopies() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())

        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        assertEquals(listOf(goblin.copy(count = 2)), viewModel.state.value.entries)
        assertEquals(emptyList(), viewModel.state.value.loading)
    }

    @Test
    fun aFailedLoadShowsTheErrorAndAddsNothing() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(detailResults = listOf(DataResult.Failure(DataError.Network)))
        val viewModel = EncounterViewModel(repository)

        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        assertEquals(DataError.Network, viewModel.state.value.error)
        assertEquals(emptyList(), viewModel.state.value.entries)
        assertEquals(emptyList(), viewModel.state.value.loading)

        viewModel.onAction(EncounterAction.DismissError)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun countsChangeAndReachingZeroRemovesTheMonster() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(EncounterAction.ChangeCount("goblin", +3))
        assertEquals(4, viewModel.state.value.entries.single().count)

        viewModel.onAction(EncounterAction.ChangeCount("goblin", -3))
        assertEquals(1, viewModel.state.value.entries.single().count)

        viewModel.onAction(EncounterAction.ChangeCount("goblin", -1))
        assertEquals(emptyList(), viewModel.state.value.entries)
    }

    @Test
    fun countsStopAtTheLimit() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()

        viewModel.onAction(EncounterAction.ChangeCount("goblin", +100))

        assertEquals(MAX_COPIES, viewModel.state.value.entries.single().count)
    }

    @Test
    fun removeAndClearEmptyTheEncounter() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(EncounterAction.ChangeCount("goblin", +2))

        viewModel.onAction(EncounterAction.Remove("goblin"))
        assertEquals(emptyList(), viewModel.state.value.entries)

        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(EncounterAction.Clear)
        assertEquals(emptyList(), viewModel.state.value.entries)
    }

    @Test
    fun recommendedRatingsFollowTheChosenDifficultyAndTheMonsters() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        assertNull(viewModel.state.value.recommendedRatings)

        viewModel.onAction(EncounterAction.SetRecommendation(Difficulty.Easy))
        assertEquals(listOf(0.0, 0.125, 0.25, 0.5), viewModel.state.value.recommendedRatings)

        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()
        assertEquals(listOf(0.0, 0.125, 0.25), viewModel.state.value.recommendedRatings)

        viewModel.onAction(EncounterAction.SetRecommendation(null))
        assertNull(viewModel.state.value.recommendedRatings)
    }

    @Test
    fun theAssessmentFollowsThePartyAndTheMonsters() = runTest(dispatcher) {
        val viewModel = EncounterViewModel(FakeMonsterRepository())
        viewModel.onAction(EncounterAction.AddMonster("goblin", "Goblin"))
        advanceUntilIdle()
        viewModel.onAction(EncounterAction.ChangeCount("goblin", +3))

        // Four goblins (200 XP, x2) against four first level characters.
        assertEquals(Difficulty.Deadly, viewModel.state.value.assessment.difficulty)

        viewModel.onAction(EncounterAction.SetPartyLevel(5))
        assertEquals(Difficulty.Trivial, viewModel.state.value.assessment.difficulty)
        assertEquals(PreviewMonsters.goblin.xp * 4, viewModel.state.value.assessment.totalXp)
    }
}
