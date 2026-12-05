package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ReferenceViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val conditions = listOf(ReferenceEntry("blinded", "Blinded"), ReferenceEntry("prone", "Prone"))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startsOnClassesAndLoadsThem() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = ReferenceViewModel(repository)

        assertEquals(ReferenceListState.Loading, viewModel.state.value.list)
        advanceUntilIdle()

        assertEquals(ReferenceKind.Classes, viewModel.state.value.kind)
        assertEquals(ReferenceListState.Content(PreviewReference.classes), viewModel.state.value.list)
        assertEquals(listOf(ReferenceKind.Classes), repository.listCalls)
    }

    @Test
    fun selectingAKindLoadsItsList() = runTest(dispatcher) {
        val repository = FakeReferenceRepository(mapOf(ReferenceKind.Conditions to listOf(DataResult.Success(conditions))))
        val viewModel = ReferenceViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Conditions))
        advanceUntilIdle()

        assertEquals(ReferenceKind.Conditions, viewModel.state.value.kind)
        assertEquals(ReferenceListState.Content(conditions), viewModel.state.value.list)
        assertEquals(listOf(ReferenceKind.Classes, ReferenceKind.Conditions), repository.listCalls)
    }

    @Test
    fun theOldKindsEntriesAreNeverShownUnderTheNewKind() = runTest(dispatcher) {
        val gate = CompletableDeferred<Unit>()
        val repository = object : ReferenceRepository {
            override suspend fun entries(kind: ReferenceKind): DataResult<List<ReferenceEntry>, DataError> {
                if (kind == ReferenceKind.Conditions) gate.await()
                return DataResult.Success(if (kind == ReferenceKind.Conditions) conditions else PreviewReference.classes)
            }

            override suspend fun document(kind: ReferenceKind, index: String) = DataResult.Failure(DataError.NotFound)
        }
        val viewModel = ReferenceViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Conditions))
        runCurrent()

        // The new kind is selected, its request is still waiting, and the old list is gone.
        assertEquals(ReferenceKind.Conditions, viewModel.state.value.kind)
        assertEquals(ReferenceListState.Loading, viewModel.state.value.list)

        gate.complete(Unit)
        advanceUntilIdle()

        assertEquals(ReferenceListState.Content(conditions), viewModel.state.value.list)
    }

    @Test
    fun selectingTheSameKindAgainDoesNothing() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = ReferenceViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Classes))
        advanceUntilIdle()

        assertEquals(1, repository.listCalls.size)
    }

    @Test
    fun searchFiltersOnTheDeviceIgnoringCaseWithoutNewRequests() = runTest(dispatcher) {
        val repository = FakeReferenceRepository()
        val viewModel = ReferenceViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.QueryChanged(" WIZ "))
        advanceUntilIdle()

        assertEquals(" WIZ ", viewModel.state.value.query)
        assertEquals(
            ReferenceListState.Content(listOf(ReferenceEntry("wizard", "Wizard"))),
            viewModel.state.value.list,
        )
        assertEquals(1, repository.listCalls.size)
    }

    @Test
    fun aSearchWithoutMatchesShowsTheEmptyStateAndClearingBringsTheListBack() = runTest(dispatcher) {
        val viewModel = ReferenceViewModel(FakeReferenceRepository())
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.QueryChanged("zzz"))
        advanceUntilIdle()
        assertEquals(ReferenceListState.Empty, viewModel.state.value.list)

        viewModel.onAction(ReferenceAction.QueryChanged(""))
        advanceUntilIdle()
        assertEquals(ReferenceListState.Content(PreviewReference.classes), viewModel.state.value.list)
    }

    @Test
    fun theSearchStartsClosedAndClosingItClearsTheSearch() = runTest(dispatcher) {
        val viewModel = ReferenceViewModel(FakeReferenceRepository())
        advanceUntilIdle()
        assertEquals(false, viewModel.state.value.isSearchOpen)

        viewModel.onAction(ReferenceAction.SearchOpened)
        viewModel.onAction(ReferenceAction.QueryChanged("wiz"))
        advanceUntilIdle()
        assertEquals(true, viewModel.state.value.isSearchOpen)
        assertEquals(ReferenceListState.Content(listOf(ReferenceEntry("wizard", "Wizard"))), viewModel.state.value.list)

        viewModel.onAction(ReferenceAction.SearchClosed)
        advanceUntilIdle()
        assertEquals(false, viewModel.state.value.isSearchOpen)
        assertEquals("", viewModel.state.value.query)
        assertEquals(ReferenceListState.Content(PreviewReference.classes), viewModel.state.value.list)
    }

    @Test
    fun theSearchStaysWhenTheKindChanges() = runTest(dispatcher) {
        val repository = FakeReferenceRepository(mapOf(ReferenceKind.Conditions to listOf(DataResult.Success(conditions))))
        val viewModel = ReferenceViewModel(repository)
        advanceUntilIdle()

        viewModel.onAction(ReferenceAction.QueryChanged("pro"))
        viewModel.onAction(ReferenceAction.KindSelected(ReferenceKind.Conditions))
        advanceUntilIdle()

        assertEquals(ReferenceListState.Content(listOf(ReferenceEntry("prone", "Prone"))), viewModel.state.value.list)
    }

    @Test
    fun errorThenRetryLoadsAgain() = runTest(dispatcher) {
        val repository = FakeReferenceRepository(
            mapOf(
                ReferenceKind.Classes to listOf(
                    DataResult.Failure(DataError.Network),
                    DataResult.Success(PreviewReference.classes),
                ),
            ),
        )
        val viewModel = ReferenceViewModel(repository)
        advanceUntilIdle()
        assertEquals(ReferenceListState.Error(DataError.Network), viewModel.state.value.list)

        viewModel.onAction(ReferenceAction.Retry)
        advanceUntilIdle()

        assertEquals(ReferenceListState.Content(PreviewReference.classes), viewModel.state.value.list)
        assertEquals(2, repository.listCalls.size)
    }

    @Test
    fun keysRoundTrip() {
        assertEquals("Classes/wizard", entryKey(ReferenceKind.Classes, "wizard"))
        assertEquals(ReferenceKind.Rules to "time", parseEntryKey(entryKey(ReferenceKind.Rules, "time")))
        assertEquals(null, parseEntryKey("Spells/fireball"))
    }
}
