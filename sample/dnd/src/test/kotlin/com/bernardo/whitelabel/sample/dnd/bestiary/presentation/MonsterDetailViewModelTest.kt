package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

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
class MonsterDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsTheMonsterForItsIndex() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = MonsterDetailViewModel("goblin", repository, FakeFavoriteRepository())

        viewModel.state.test {
            assertEquals(MonsterDetailUiState.Loading, awaitItem())
            assertEquals(MonsterDetailUiState.Content(PreviewMonsters.goblin), awaitItem())
        }
        assertEquals(listOf("goblin"), repository.detailCalls)
    }

    @Test
    fun errorThenRetryShowsTheMonster() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(
            detailResults = listOf(DataResult.Failure(DataError.NotFound), DataResult.Success(PreviewMonsters.goblin)),
        )
        val viewModel = MonsterDetailViewModel("goblin", repository, FakeFavoriteRepository())

        viewModel.state.test {
            assertEquals(MonsterDetailUiState.Loading, awaitItem())
            assertEquals(MonsterDetailUiState.Error(DataError.NotFound), awaitItem())

            viewModel.onAction(MonsterDetailAction.Retry)

            assertEquals(MonsterDetailUiState.Loading, awaitItem())
            assertEquals(MonsterDetailUiState.Content(PreviewMonsters.goblin), awaitItem())
        }
    }

    @Test
    fun aSavedMonsterIsShownAsFavorite() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(listOf(Favorite(FavoriteKind.Monster, "goblin", "Goblin")))
        val viewModel = MonsterDetailViewModel("goblin", FakeMonsterRepository(), favorites)
        advanceUntilIdle()

        assertEquals(MonsterDetailUiState.Content(PreviewMonsters.goblin, isFavorite = true), viewModel.state.value)
    }

    @Test
    fun togglingSavesAndRemovesTheMonster() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = MonsterDetailViewModel("goblin", FakeMonsterRepository(), favorites)
        advanceUntilIdle()

        viewModel.onAction(MonsterDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(listOf(Favorite(FavoriteKind.Monster, "goblin", "Goblin")), favorites.current)
        assertEquals(MonsterDetailUiState.Content(PreviewMonsters.goblin, isFavorite = true), viewModel.state.value)

        viewModel.onAction(MonsterDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(emptyList(), favorites.current)
        assertEquals(MonsterDetailUiState.Content(PreviewMonsters.goblin, isFavorite = false), viewModel.state.value)
    }

    @Test
    fun togglingBeforeTheMonsterLoadsDoesNothing() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = MonsterDetailViewModel("goblin", FakeMonsterRepository(), favorites)

        viewModel.onAction(MonsterDetailAction.ToggleFavorite)
        advanceUntilIdle()

        assertEquals(emptyList(), favorites.current)
    }
}
