package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SpellbookViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsEverySpellOnStart() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellbookViewModel(repository, FakeFavoriteRepository())

        assertEquals(SpellListState.Loading, viewModel.state.value.list)
        advanceUntilIdle()

        assertEquals(SpellListState.Content(PreviewSpells.summaries), viewModel.state.value.list)
        assertEquals(listOf(SpellQuery("", null, null)), repository.listCalls)
    }

    @Test
    fun typingIsDebouncedIntoOneSearch() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellbookViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(SpellbookAction.QueryChanged("f"))
        advanceTimeBy(100)
        viewModel.onAction(SpellbookAction.QueryChanged("fir"))
        assertEquals("fir", viewModel.state.value.query)
        advanceUntilIdle()

        assertEquals(listOf(SpellQuery("", null, null), SpellQuery("fir", null, null)), repository.listCalls)
    }

    @Test
    fun levelZeroAndSchoolAreSentAndShown() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellbookViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(SpellbookAction.LevelSelected(0))
        advanceUntilIdle()
        viewModel.onAction(SpellbookAction.SchoolSelected(SpellSchool.Evocation))
        advanceUntilIdle()

        assertEquals(0, viewModel.state.value.level)
        assertEquals(SpellSchool.Evocation, viewModel.state.value.school)
        assertEquals(SpellQuery("", 0, SpellSchool.Evocation), repository.listCalls.last())
    }

    @Test
    fun noResultsShowTheEmptyState() = runTest(dispatcher) {
        val viewModel = SpellbookViewModel(
            FakeSpellRepository(listResults = listOf(DataResult.Success(emptyList()))),
            FakeFavoriteRepository(),
        )
        advanceUntilIdle()

        assertEquals(SpellListState.Empty, viewModel.state.value.list)
    }

    @Test
    fun errorThenRetryLoadsAgain() = runTest(dispatcher) {
        val repository = FakeSpellRepository(
            listResults = listOf(DataResult.Failure(DataError.Network), DataResult.Success(PreviewSpells.summaries)),
        )
        val viewModel = SpellbookViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()
        assertEquals(SpellListState.Error(DataError.Network), viewModel.state.value.list)

        viewModel.onAction(SpellbookAction.Retry)
        advanceUntilIdle()

        assertEquals(SpellListState.Content(PreviewSpells.summaries), viewModel.state.value.list)
        assertEquals(2, repository.listCalls.size)
    }

    @Test
    fun togglingASpellSavesItWithItsLevelAndRemovesItAgain() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = SpellbookViewModel(FakeSpellRepository(), favorites)
        advanceUntilIdle()
        val fireball = PreviewSpells.summaries.first { it.index == "fireball" }

        viewModel.onAction(SpellbookAction.ToggleFavorite(fireball))
        advanceUntilIdle()

        assertEquals(setOf("fireball"), viewModel.state.value.favorites)
        assertEquals(listOf(Favorite(FavoriteKind.Spell, "fireball", "Fireball", 3)), favorites.current)

        viewModel.onAction(SpellbookAction.ToggleFavorite(fireball))
        advanceUntilIdle()

        assertEquals(emptySet(), viewModel.state.value.favorites)
    }

    @Test
    fun onlySpellFavoritesAreShownAsFavorites() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(
            listOf(Favorite(FavoriteKind.Monster, "lion", "Lion"), Favorite(FavoriteKind.Spell, "fireball", "Fireball", 3)),
        )
        val viewModel = SpellbookViewModel(FakeSpellRepository(), favorites)
        advanceUntilIdle()

        assertEquals(setOf("fireball"), viewModel.state.value.favorites)
    }
}
