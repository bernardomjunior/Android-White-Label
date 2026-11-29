package com.bernardo.whitelabel.core.network

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.serializer
import kotlin.reflect.KType
import kotlin.reflect.typeOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class NetworkContractTest {

    @Serializable
    private data class User(val id: Int, val name: String)

    private class RecordingClient : NetworkClient {
        var lastRequest: NetworkRequest? = null
        var lastType: KType? = null

        @Suppress("UNCHECKED_CAST")
        override suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T> {
            lastRequest = request
            lastType = responseType
            return NetworkResult.Success(Unit as T, statusCode = 204, headers = emptyMap())
        }
    }

    @Test
    fun reifiedExecuteForwardsTheResponseType() = runTest {
        val client = RecordingClient()
        val request = NetworkRequest(HttpMethod.GET, "/users")

        client.execute<List<User>>(request)

        assertEquals(request, client.lastRequest)
        assertEquals(typeOf<List<User>>(), client.lastType)
    }

    @Test
    fun requestDefaultsAreEmpty() {
        val request = NetworkRequest(HttpMethod.GET, "/health")

        assertEquals(emptyMap(), request.headers)
        assertEquals(emptyMap(), request.queryParams)
        assertEquals(null, request.body)
        assertEquals(null, request.timeoutMillis)
    }

    @Test
    fun jsonBodyUsesTheSerializerOfTheValueType() {
        val user = User(id = 1, name = "Jane")

        val body = jsonBody(user)

        assertIs<NetworkBody.Json<*>>(body)
        assertEquals(user, body.value)
        assertEquals(serializer<User>().descriptor, body.serializer.descriptor)
    }

    @Test
    fun failuresAreValuesOfNetworkResult() {
        val results: List<NetworkResult<Nothing>> = listOf(
            NetworkResult.Failure.Http(statusCode = 404, body = null, headers = emptyMap()),
            NetworkResult.Failure.Network(RuntimeException("offline")),
            NetworkResult.Failure.Timeout(RuntimeException("slow")),
            NetworkResult.Failure.Serialization(RuntimeException("bad json")),
        )

        results.forEach { assertIs<NetworkResult.Failure>(it) }
    }
}
