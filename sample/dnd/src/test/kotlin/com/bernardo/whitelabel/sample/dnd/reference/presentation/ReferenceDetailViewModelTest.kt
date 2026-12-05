package com.bernardo.whitelabel.sample.dnd.reference.presentation

import app.cash.turbine.test
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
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
class ReferenceDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsTheEntryForItsKindAndIndex() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = ReferenceDetailViewModel(ReferenceKind.Classes, "wizard", repository)

        viewModel.state.test {
            assertEquals(ReferenceDetailUiState.Loading, awaitItem())
            assertEquals(ReferenceDetailUiState.Content(PreviewReference.wizard), awaitItem())
        }
        assertEquals(listOf(ReferenceKind.Classes to "wizard"), repository.detailCalls)
    }

    @Test
    fun errorThenRetryShowsTheEntry() = runTest(dispatcher) {
        val repository = FakeReferenceRepository(
            detailResults = listOf(DataResult.Failure(DataError.NotFound), DataResult.Success(PreviewReference.wizard)),
        )
        val viewModel = ReferenceDetailViewModel(ReferenceKind.Classes, "wizard", repository)

        viewModel.state.test {
            assertEquals(ReferenceDetailUiState.Loading, awaitItem())
            assertEquals(ReferenceDetailUiState.Error(DataError.NotFound), awaitItem())

            viewModel.onAction(ReferenceDetailAction.Retry)

            assertEquals(ReferenceDetailUiState.Loading, awaitItem())
            assertEquals(ReferenceDetailUiState.Content(PreviewReference.wizard), awaitItem())
        }
    }
}
