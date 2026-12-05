package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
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

@OptIn(ExperimentalCoroutinesApi::class)
class SpellDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsTheSpellForItsIndex() = runTest(dispatcher) {
        val repository = FakeSpellRepository()
        val viewModel = SpellDetailViewModel("fireball", repository, FakeFavoriteRepository())

        viewModel.state.test {
            assertEquals(SpellDetailUiState.Loading, awaitItem())
            assertEquals(SpellDetailUiState.Content(PreviewSpells.fireball), awaitItem())
        }
        assertEquals(listOf("fireball"), repository.detailCalls)
    }

    @Test
    fun errorThenRetryShowsTheSpell() = runTest(dispatcher) {
        val repository = FakeSpellRepository(
            detailResults = listOf(DataResult.Failure(DataError.NotFound), DataResult.Success(PreviewSpells.fireball)),
        )
        val viewModel = SpellDetailViewModel("fireball", repository, FakeFavoriteRepository())

        viewModel.state.test {
            assertEquals(SpellDetailUiState.Loading, awaitItem())
            assertEquals(SpellDetailUiState.Error(DataError.NotFound), awaitItem())

            viewModel.onAction(SpellDetailAction.Retry)

            assertEquals(SpellDetailUiState.Loading, awaitItem())
            assertEquals(SpellDetailUiState.Content(PreviewSpells.fireball), awaitItem())
        }
    }

    @Test
    fun aSavedSpellIsShownAsFavorite() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(listOf(Favorite(FavoriteKind.Spell, "fireball", "Fireball", 3)))
        val viewModel = SpellDetailViewModel("fireball", FakeSpellRepository(), favorites)
        advanceUntilIdle()

        assertEquals(SpellDetailUiState.Content(PreviewSpells.fireball, isFavorite = true), viewModel.state.value)
    }

    @Test
    fun togglingSavesTheSpellWithItsLevel() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = SpellDetailViewModel("fireball", FakeSpellRepository(), favorites)
        advanceUntilIdle()

        viewModel.onAction(SpellDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(listOf(Favorite(FavoriteKind.Spell, "fireball", "Fireball", 3)), favorites.current)
    }
}
