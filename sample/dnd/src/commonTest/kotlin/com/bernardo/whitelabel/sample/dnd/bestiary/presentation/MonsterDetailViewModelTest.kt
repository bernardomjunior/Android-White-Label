package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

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
class MonsterDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsTheMonsterForItsIndex() = runTest(dispatcher) {
        val repository = FakeMonsterRepository()
        val viewModel = MonsterDetailViewModel("goblin", repository)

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
        val viewModel = MonsterDetailViewModel("goblin", repository)

        viewModel.state.test {
            assertEquals(MonsterDetailUiState.Loading, awaitItem())
            assertEquals(MonsterDetailUiState.Error(DataError.NotFound), awaitItem())

            viewModel.onAction(MonsterDetailAction.Retry)

            assertEquals(MonsterDetailUiState.Loading, awaitItem())
            assertEquals(MonsterDetailUiState.Content(PreviewMonsters.goblin), awaitItem())
        }
    }
}
