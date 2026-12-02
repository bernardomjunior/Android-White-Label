package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.FakeMonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.PreviewMonsters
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
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val goblin = Favorite(FavoriteKind.Monster, "goblin", "Goblin")
    private val fireball = Favorite(FavoriteKind.Spell, "fireball", "Fireball", level = 3)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsLoadingThenShowsTheEmptyState() = runTest(dispatcher) {
        val viewModel = FavoritesViewModel(FakeFavoriteRepository(), FakeMonsterRepository())

        assertEquals(FavoritesUiState.Loading, viewModel.state.value)
        advanceUntilIdle()

        assertEquals(FavoritesUiState.Empty, viewModel.state.value)
    }

    @Test
    fun groupsFavoritesByKind() = runTest(dispatcher) {
        val viewModel = FavoritesViewModel(FakeFavoriteRepository(listOf(fireball, goblin)), FakeMonsterRepository())
        advanceUntilIdle()

        assertEquals(FavoritesUiState.Content(monsters = listOf(goblin), spells = listOf(fireball)), viewModel.state.value)
    }

    @Test
    fun removingTheLastFavoriteShowsTheEmptyState() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(listOf(goblin))
        val viewModel = FavoritesViewModel(favorites, FakeMonsterRepository())
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.Remove(goblin))
        advanceUntilIdle()

        assertEquals(emptyList(), favorites.current)
        assertEquals(FavoritesUiState.Empty, viewModel.state.value)
    }

    @Test
    fun aShownMonsterGetsItsPictureOnce() = runTest(dispatcher) {
        val monsters = FakeMonsterRepository(
            detailResults = listOf(DataResult.Success(PreviewMonsters.goblin.copy(imageUrl = "https://example.test/goblin.png"))),
        )
        val viewModel = FavoritesViewModel(FakeFavoriteRepository(listOf(goblin)), monsters)
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        advanceUntilIdle()

        val content = assertIs<FavoritesUiState.Content>(viewModel.state.value)
        assertEquals(mapOf("goblin" to "https://example.test/goblin.png"), content.monsterImages)
        assertEquals(listOf("goblin"), monsters.detailCalls)
    }

    @Test
    fun aFailedPictureLookupIsTriedAgain() = runTest(dispatcher) {
        val monsters = FakeMonsterRepository(detailResults = listOf(DataResult.Failure(DataError.Network)))
        val viewModel = FavoritesViewModel(FakeFavoriteRepository(listOf(goblin)), monsters)
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        advanceUntilIdle()
        viewModel.onAction(FavoritesAction.MonsterShown("goblin"))
        advanceUntilIdle()

        assertEquals(listOf("goblin", "goblin"), monsters.detailCalls)
    }

    @Test
    fun keysRoundTrip() {
        assertEquals("Monster/goblin", goblin.key())
        assertEquals(FavoriteKind.Spell to "fireball", parseFavoriteKey(fireball.key()))
        assertEquals(null, parseFavoriteKey("Dragon/goblin"))
    }
}
