package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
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
class BestiaryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsEveryMonsterOnStart() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())

        assertEquals(MonsterListState.Loading, viewModel.state.value.list)
        advanceUntilIdle()

        assertEquals(MonsterListState.Content(PreviewMonsters.summaries), viewModel.state.value.list)
        assertEquals(listOf<Pair<String, Double?>>("" to null), repository.listCalls)
    }

    @Test
    fun typingIsDebouncedIntoOneSearch() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.QueryChanged("g"))
        advanceTimeBy(100)
        viewModel.onAction(BestiaryAction.QueryChanged("go"))
        advanceTimeBy(100)
        viewModel.onAction(BestiaryAction.QueryChanged("gob"))
        assertEquals("gob", viewModel.state.value.query)
        advanceUntilIdle()

        assertEquals(listOf<Pair<String, Double?>>("" to null, "gob" to null), repository.listCalls)
    }

    @Test
    fun challengeRatingIsSentAndShown() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.ChallengeRatingSelected(0.25))
        advanceUntilIdle()

        assertEquals(0.25, viewModel.state.value.challengeRating)
        assertEquals<Pair<String, Double?>>("" to 0.25, repository.listCalls.last())
    }

    @Test
    fun noResultsShowTheEmptyState() = runTest(dispatcher) {
        val viewModel = BestiaryViewModel(
            FakeMonsterRepository(listResults = listOf(DataResult.Success(emptyList()))),
            FakeFavoriteRepository(),
        )
        advanceUntilIdle()

        assertEquals(MonsterListState.Empty, viewModel.state.value.list)
    }

    @Test
    fun errorThenRetryLoadsAgain() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(
            listResults = listOf(DataResult.Failure(DataError.Network), DataResult.Success(PreviewMonsters.summaries)),
        )
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()
        assertEquals(MonsterListState.Error(DataError.Network), viewModel.state.value.list)

        viewModel.onAction(BestiaryAction.Retry)
        advanceUntilIdle()

        assertEquals(MonsterListState.Content(PreviewMonsters.summaries), viewModel.state.value.list)
        assertEquals(2, repository.listCalls.size)
    }

    @Test
    fun togglingAMonsterAddsAndRemovesItAsAFavorite() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository()
        val viewModel = BestiaryViewModel(FakeMonsterRepository(), favorites)
        advanceUntilIdle()
        val goblin = PreviewMonsters.summaries.first()

        viewModel.onAction(BestiaryAction.ToggleFavorite(goblin))
        advanceUntilIdle()

        assertEquals(setOf(goblin.index), viewModel.state.value.favorites)
        assertEquals(listOf(Favorite(FavoriteKind.Monster, goblin.index, goblin.name)), favorites.current)

        viewModel.onAction(BestiaryAction.ToggleFavorite(goblin))
        advanceUntilIdle()

        assertEquals(emptySet(), viewModel.state.value.favorites)
    }

    @Test
    fun onlyMonsterFavoritesAreShownAsFavorites() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(
            listOf(Favorite(FavoriteKind.Spell, "fireball", "Fireball", 3), Favorite(FavoriteKind.Monster, "lion", "Lion")),
        )
        val viewModel = BestiaryViewModel(FakeMonsterRepository(), favorites)
        advanceUntilIdle()

        assertEquals(setOf("lion"), viewModel.state.value.favorites)
    }
}
