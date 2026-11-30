package com.bernardo.whitelabel.shared.health

import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.reflect.KType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HealthViewModelTest {

    private class FakeNetworkClient(var result: NetworkResult<String>) : NetworkClient {
        val requests = mutableListOf<NetworkRequest>()

        @Suppress("UNCHECKED_CAST")
        override suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T> {
            requests += request
            return result as NetworkResult<T>
        }
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsHealthOnCreationAndShowsSuccess() {
        val client = FakeNetworkClient(NetworkResult.Success("""{"status":"ok"}""", 200, emptyMap()))

        val viewModel = HealthViewModel(client)

        assertEquals(HealthUiState.Success(200, """{"status":"ok"}"""), viewModel.state.value)
        assertEquals("/health", client.requests.single().path)
    }

    @Test
    fun refreshCallsAgainAndShowsTheNewOutcome() {
        val client = FakeNetworkClient(NetworkResult.Failure.Timeout(RuntimeException("slow")))
        val viewModel = HealthViewModel(client)
        assertEquals(HealthUiState.Failure(HealthFailureKind.Timeout, detail = "slow"), viewModel.state.value)

        client.result = NetworkResult.Success("ok", 200, emptyMap())
        viewModel.onAction(HealthAction.Refresh)

        assertEquals(HealthUiState.Success(200, "ok"), viewModel.state.value)
        assertEquals(2, client.requests.size)
    }

    @Test
    fun mapsEveryFailureKind() {
        assertEquals(
            HealthUiState.Failure(HealthFailureKind.Http, 404, "nope"),
            NetworkResult.Failure.Http(404, "nope", emptyMap()).toHealthUiState(),
        )
        assertEquals(
            HealthUiState.Failure(HealthFailureKind.Serialization, detail = "bad"),
            NetworkResult.Failure.Serialization(RuntimeException("bad")).toHealthUiState(),
        )
        assertEquals(
            HealthUiState.Failure(HealthFailureKind.Generic, detail = "No mock found for GET /x"),
            NetworkResult.Failure.Generic(RuntimeException("No mock found for GET /x")).toHealthUiState(),
        )
    }
}
