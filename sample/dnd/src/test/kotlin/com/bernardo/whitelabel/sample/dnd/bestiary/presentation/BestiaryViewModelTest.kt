package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterBrief
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.CompletableDeferred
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
    fun onlyChallengeRatingsAsksForEachRatingAndMergesTheResults() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(listOf(0.25, 0.5)))
        advanceUntilIdle()

        assertEquals(
            listOf<Pair<String, Double?>>("" to null, "" to 0.25, "" to 0.5),
            repository.listCalls,
        )
        // Both ratings returned the same monsters: each shows once, by name.
        assertEquals(MonsterListState.Content(PreviewMonsters.summaries), viewModel.state.value.list)
    }

    @Test
    fun onlyNoChallengeRatingsShowsTheEmptyStateWithoutRequests() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(emptyList()))
        advanceUntilIdle()

        assertEquals(MonsterListState.Empty, viewModel.state.value.list)
        assertEquals(1, repository.listCalls.size)
    }

    @Test
    fun clearingTheRatingLimitLoadsTheFullListAgain() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()
        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(listOf(1.0)))
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.OnlyChallengeRatings(null))
        advanceUntilIdle()

        assertEquals<Pair<String, Double?>>("" to null, repository.listCalls.last())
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

    @Test
    fun aRowShownLoadsItsBriefOnlyOnce() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()
        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()

        assertEquals(listOf("goblin"), repository.detailCalls)
        assertEquals(
            mapOf("goblin" to MonsterBrief(type = "humanoid", challengeRating = 0.25, imageUrl = null)),
            viewModel.state.value.briefs,
        )
    }

    @Test
    fun aFailedBriefIsTriedAgainTheNextTimeTheRowIsShown() = runTest(dispatcher) {
        val repository = FakeMonsterRepository(
            detailResults = listOf(DataResult.Failure(DataError.Network), DataResult.Success(PreviewMonsters.goblin)),
        )
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()
        assertEquals(emptyMap(), viewModel.state.value.briefs)

        viewModel.onAction(BestiaryAction.RowShown("goblin"))
        advanceUntilIdle()

        assertEquals(2, repository.detailCalls.size)
        assertEquals(setOf("goblin"), viewModel.state.value.briefs.keys)
    }

    @Test
    fun atMostFourBriefsLoadAtTheSameTime() = runTest(dispatcher) {
        val repository = GatedMonsterRepository()
        val viewModel = BestiaryViewModel(repository, FakeFavoriteRepository())
        advanceUntilIdle()

        repeat(10) { viewModel.onAction(BestiaryAction.RowShown("monster-$it")) }
        advanceUntilIdle()

        assertEquals(MAX_PARALLEL_BRIEFS, repository.running)
        assertEquals(MAX_PARALLEL_BRIEFS, repository.maxRunning)

        repository.gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(10, viewModel.state.value.briefs.size)
        assertEquals(MAX_PARALLEL_BRIEFS, repository.maxRunning)
    }
}

/** Detail requests wait on [gate], and the number running at once is recorded. */
private class GatedMonsterRepository : MonsterRepository {
    val gate = CompletableDeferred<Unit>()
    var running = 0
        private set
    var maxRunning = 0
        private set

    override suspend fun monsters(query: String, challengeRating: Double?): DataResult<List<MonsterSummary>, DataError> =
        DataResult.Success(emptyList())

    override suspend fun monster(index: String): DataResult<Monster, DataError> {
        running++
        maxRunning = maxOf(maxRunning, running)
        gate.await()
        running--
        return DataResult.Success(PreviewMonsters.goblin)
    }
}
