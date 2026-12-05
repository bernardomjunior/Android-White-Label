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
        private fun <T> record(request: NetworkRequest, responseType: KType): NetworkResult<T> {
            lastRequest = request
            lastType = responseType
            return NetworkResult.Success(Unit as T, statusCode = 204, headers = emptyMap())
        }

        override suspend fun <T> get(
            path: String,
            responseType: KType,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> =
            record(NetworkRequest(HttpMethod.GET, path, headers, queryParams, null, timeoutMillis), responseType)

        override suspend fun <T> post(
            path: String,
            responseType: KType,
            body: NetworkBody?,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> =
            record(NetworkRequest(HttpMethod.POST, path, headers, queryParams, body, timeoutMillis), responseType)

        override suspend fun <T> put(
            path: String,
            responseType: KType,
            body: NetworkBody?,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> =
            record(NetworkRequest(HttpMethod.PUT, path, headers, queryParams, body, timeoutMillis), responseType)

        override suspend fun <T> patch(
            path: String,
            responseType: KType,
            body: NetworkBody?,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> =
            record(NetworkRequest(HttpMethod.PATCH, path, headers, queryParams, body, timeoutMillis), responseType)

        override suspend fun <T> delete(
            path: String,
            responseType: KType,
            body: NetworkBody?,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> =
            record(NetworkRequest(HttpMethod.DELETE, path, headers, queryParams, body, timeoutMillis), responseType)

        override suspend fun head(
            path: String,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<Unit> =
            record(NetworkRequest(HttpMethod.HEAD, path, headers, queryParams, null, timeoutMillis), typeOf<Unit>())

        override suspend fun <T> options(
            path: String,
            responseType: KType,
            queryParams: Map<String, String>,
            headers: Map<String, String>,
            timeoutMillis: Long?,
        ): NetworkResult<T> =
            record(NetworkRequest(HttpMethod.OPTIONS, path, headers, queryParams, null, timeoutMillis), responseType)
    }

    @Test
    fun reifiedHelpersForwardTheResponseType() = runTest {
        val client = RecordingClient()

        client.get<List<User>>("/users")

        assertEquals(NetworkRequest(HttpMethod.GET, "/users"), client.lastRequest)
        assertEquals(typeOf<List<User>>(), client.lastType)
    }

    @Test
    fun reifiedHelpersForwardEveryArgument() = runTest {
        val client = RecordingClient()
        val body = NetworkBody.Text("hello")
        val query = mapOf("page" to "2")
        val headers = mapOf("X-Client" to "app")

        suspend fun assertSent(method: HttpMethod, sentBody: NetworkBody?, call: suspend () -> Unit) {
            call()
            assertEquals(NetworkRequest(method, "/users", headers, query, sentBody, 500), client.lastRequest)
            assertEquals(typeOf<Unit>(), client.lastType)
        }

        assertSent(HttpMethod.GET, null) { client.get<Unit>("/users", query, headers, 500) }
        assertSent(HttpMethod.POST, body) { client.post<Unit>("/users", body, query, headers, 500) }
        assertSent(HttpMethod.PUT, body) { client.put<Unit>("/users", body, query, headers, 500) }
        assertSent(HttpMethod.PATCH, body) { client.patch<Unit>("/users", body, query, headers, 500) }
        assertSent(HttpMethod.DELETE, body) { client.delete<Unit>("/users", body, query, headers, 500) }
        assertSent(HttpMethod.HEAD, null) { client.head("/users", query, headers, 500) }
        assertSent(HttpMethod.OPTIONS, null) { client.options<Unit>("/users", query, headers, 500) }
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
            NetworkResult.Failure.Generic(RuntimeException("offline")),
            NetworkResult.Failure.Timeout(RuntimeException("slow")),
            NetworkResult.Failure.Serialization(RuntimeException("bad json")),
        )

        results.forEach { assertIs<NetworkResult.Failure>(it) }
    }
}
