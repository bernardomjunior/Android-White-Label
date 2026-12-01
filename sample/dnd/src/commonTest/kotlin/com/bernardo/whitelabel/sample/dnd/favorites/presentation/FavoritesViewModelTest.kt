package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import com.bernardo.whitelabel.sample.dnd.common.FakeFavoriteRepository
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
        val viewModel = FavoritesViewModel(FakeFavoriteRepository())

        assertEquals(FavoritesUiState.Loading, viewModel.state.value)
        advanceUntilIdle()

        assertEquals(FavoritesUiState.Empty, viewModel.state.value)
    }

    @Test
    fun groupsFavoritesByKind() = runTest(dispatcher) {
        val viewModel = FavoritesViewModel(FakeFavoriteRepository(listOf(fireball, goblin)))
        advanceUntilIdle()

        assertEquals(FavoritesUiState.Content(monsters = listOf(goblin), spells = listOf(fireball)), viewModel.state.value)
    }

    @Test
    fun removingTheLastFavoriteShowsTheEmptyState() = runTest(dispatcher) {
        val favorites = FakeFavoriteRepository(listOf(goblin))
        val viewModel = FavoritesViewModel(favorites)
        advanceUntilIdle()

        viewModel.onAction(FavoritesAction.Remove(goblin))
        advanceUntilIdle()

        assertEquals(emptyList(), favorites.current)
        assertEquals(FavoritesUiState.Empty, viewModel.state.value)
    }

    @Test
    fun keysRoundTrip() {
        assertEquals("Monster/goblin", goblin.key())
        assertEquals(FavoriteKind.Spell to "fireball", parseFavoriteKey(fireball.key()))
        assertEquals(null, parseFavoriteKey("Dragon/goblin"))
    }
}
