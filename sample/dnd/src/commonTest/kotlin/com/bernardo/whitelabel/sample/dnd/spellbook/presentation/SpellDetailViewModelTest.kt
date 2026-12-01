package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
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
        val viewModel = SpellDetailViewModel("fireball", repository)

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
        val viewModel = SpellDetailViewModel("fireball", repository)

        viewModel.state.test {
            assertEquals(SpellDetailUiState.Loading, awaitItem())
            assertEquals(SpellDetailUiState.Error(DataError.NotFound), awaitItem())

            viewModel.onAction(SpellDetailAction.Retry)

            assertEquals(SpellDetailUiState.Loading, awaitItem())
            assertEquals(SpellDetailUiState.Content(PreviewSpells.fireball), awaitItem())
        }
    }
}
