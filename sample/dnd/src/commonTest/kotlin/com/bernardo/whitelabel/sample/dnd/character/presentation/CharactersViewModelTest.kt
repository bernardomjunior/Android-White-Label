package com.bernardo.whitelabel.sample.dnd.character.presentation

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
class CharactersViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun theListFollowsTheRepository() = runTest(dispatcher) {
        val repository = FakeCharacterRepository()
        val viewModel = CharactersViewModel(repository)
        assertEquals(CharactersUiState.Loading, viewModel.state.value)

        advanceUntilIdle()
        assertEquals(CharactersUiState.Empty, viewModel.state.value)

        repository.characters.value = listOf(PreviewCharacters.elara)
        advanceUntilIdle()
        assertEquals(CharactersUiState.Content(listOf(PreviewCharacters.elara)), viewModel.state.value)
    }

    @Test
    fun aSheetShowsItsCharacterUntilDeleted() = runTest(dispatcher) {
        val repository = FakeCharacterRepository(listOf(PreviewCharacters.elara, PreviewCharacters.brom))
        val viewModel = CharacterSheetViewModel(PreviewCharacters.elara.id, repository)
        advanceUntilIdle()
        assertEquals(CharacterSheetUiState.Content(PreviewCharacters.elara), viewModel.state.value)

        viewModel.onAction(CharacterSheetAction.Delete)
        advanceUntilIdle()

        assertEquals(CharacterSheetUiState.Missing, viewModel.state.value)
        assertEquals(listOf(PreviewCharacters.brom), repository.characters.value)
    }

    @Test
    fun detailKeysRoundTrip() {
        assertEquals(42L, CharacterKeys.characterId(CharacterKeys.character(42)))
        assertNull(CharacterKeys.characterId(CharacterKeys.builder(3)))
        assertEquals(true, CharacterKeys.isBuilder(CharacterKeys.builder(3)))
        assertNull(CharacterKeys.characterId("character/abc"))
    }
}
