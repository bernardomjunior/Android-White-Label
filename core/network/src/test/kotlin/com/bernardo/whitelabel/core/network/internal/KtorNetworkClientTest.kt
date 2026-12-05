package com.bernardo.whitelabel.core.network.internal

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkBody
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.RequestInterceptor
import com.bernardo.whitelabel.core.network.delete
import com.bernardo.whitelabel.core.network.get
import com.bernardo.whitelabel.core.network.jsonBody
import com.bernardo.whitelabel.core.network.options
import com.bernardo.whitelabel.core.network.patch
import com.bernardo.whitelabel.core.network.post
import com.bernardo.whitelabel.core.network.put
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class KtorNetworkClientTest {

    @Serializable
    private data class User(val id: Int, val name: String)

    private class TestConfig(
        override val baseUrl: String = "https://api.example.com/v1/",
        override val defaultHeaders: Map<String, String> = emptyMap(),
    ) : NetworkConfig {
        override val connectTimeoutMillis: Long = 5_000
        override val requestTimeoutMillis: Long = 10_000
        override val loggingEnabled: Boolean = false
    }

    private object SilentLogger : AppLogger {
        override fun debug(tag: String, message: String) = Unit
        override fun info(tag: String, message: String) = Unit
        override fun warn(tag: String, message: String, throwable: Throwable?) = Unit
        override fun error(tag: String, message: String, throwable: Throwable?) = Unit
    }

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private fun clientFor(
        config: NetworkConfig = TestConfig(),
        interceptors: List<RequestInterceptor> = emptyList(),
        handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(HttpRequestData) ->
        io.ktor.client.request.HttpResponseData,
    ) = KtorNetworkClient(
        client = createHttpClient(MockEngine(handler), config, SilentLogger),
        config = config,
        interceptors = interceptors,
        json = Json { ignoreUnknownKeys = true },
    )

    @Test
    fun successDecodesTheBodyAndKeepsStatusAndHeaders() = runTest {
        val client = clientFor { respond("""{"id":1,"name":"Jane","extra":true}""", HttpStatusCode.OK, jsonHeaders) }

        val result = client.get<User>("users/1")

        val success = assertIs<NetworkResult.Success<User>>(result)
        assertEquals(User(1, "Jane"), success.data)
        assertEquals(200, success.statusCode)
        assertEquals(listOf("application/json"), success.headers[HttpHeaders.ContentType])
    }

    @Test
    fun unitAndStringResponseTypesSkipJsonDecoding() = runTest {
        val client = clientFor { respond("plain text", HttpStatusCode.OK) }

        val unit = client.delete<Unit>("users/1")
        val text = client.get<String>("users/1")

        assertEquals(Unit, assertIs<NetworkResult.Success<Unit>>(unit).data)
        assertEquals("plain text", assertIs<NetworkResult.Success<String>>(text).data)
    }

    @Test
    fun relativePathsUseTheBaseUrlAndAbsoluteUrlsAreKept() = runTest {
        val urls = mutableListOf<String>()
        val client = clientFor { request ->
            urls += request.url.toString()
            respond("{}", HttpStatusCode.OK)
        }

        client.get<String>("/users")
        client.get<String>("https://other.example.org/ping")

        assertEquals(listOf("https://api.example.com/v1/users", "https://other.example.org/ping"), urls)
    }

    @Test
    fun queryParamsAreAppendedAndHeadersAreMergedWithRequestWinning() = runTest {
        lateinit var captured: HttpRequestData
        val config = TestConfig(defaultHeaders = mapOf("X-Brand" to "default", "Accept-Language" to "en"))
        val client = clientFor(config) { request ->
            captured = request
            respond("{}", HttpStatusCode.OK)
        }

        client.get<String>(
            path = "users",
            headers = mapOf("x-brand" to "request"),
            queryParams = mapOf("page" to "2", "q" to "a b"),
        )

        assertEquals("2", captured.url.parameters["page"])
        assertEquals("a b", captured.url.parameters["q"])
        assertEquals(listOf("request"), captured.headers.getAll("X-Brand"))
        assertEquals("en", captured.headers["Accept-Language"])
    }

    @Test
    fun jsonAndTextBodiesAreSentWithTheirContentType() = runTest {
        val bodies = mutableListOf<TextContent>()
        val client = clientFor { request ->
            bodies += request.body as TextContent
            respond("{}", HttpStatusCode.OK)
        }

        client.post<String>("users", jsonBody(User(1, "Jane")))
        client.post<String>("notes", NetworkBody.Text("hello", "text/markdown"))

        assertEquals("""{"id":1,"name":"Jane"}""", bodies[0].text)
        assertEquals("application/json", bodies[0].contentType.toString())
        assertEquals("hello", bodies[1].text)
        assertEquals("text/markdown", bodies[1].contentType.toString())
    }

    @Test
    fun interceptorsRunInOrderBeforeTheCallIsSent() = runTest {
        lateinit var captured: HttpRequestData
        val first = RequestInterceptor { it.copy(headers = it.headers + ("X-Step" to "1")) }
        val second = RequestInterceptor { it.copy(headers = it.headers + ("X-Step" to "${it.headers["X-Step"]}2")) }
        val client = clientFor(interceptors = listOf(first, second)) { request ->
            captured = request
            respond("{}", HttpStatusCode.OK)
        }

        client.get<String>("users")

        assertEquals("12", captured.headers["X-Step"])
    }

    @Test
    fun nonSuccessStatusBecomesAnHttpFailureWithTheBody() = runTest {
        val client = clientFor { respondError(HttpStatusCode.NotFound, """{"error":"missing"}""", jsonHeaders) }

        val result = client.get<User>("users/9")

        val failure = assertIs<NetworkResult.Failure.Http>(result)
        assertEquals(404, failure.statusCode)
        assertEquals("""{"error":"missing"}""", failure.body)
    }

    @Test
    fun invalidJsonBecomesASerializationFailure() = runTest {
        val client = clientFor { respond("not json", HttpStatusCode.OK, jsonHeaders) }

        val result = client.get<User>("users/1")

        assertIs<NetworkResult.Failure.Serialization>(result)
    }

    @Test
    fun timeoutExceptionsBecomeTimeoutFailures() = runTest {
        val requestTimeout = clientFor { throw HttpRequestTimeoutException("https://api.example.com", 1_000) }
        val connectTimeout = clientFor { throw ConnectTimeoutException("connect timed out") }

        assertIs<NetworkResult.Failure.Timeout>(requestTimeout.get<String>("a"))
        assertIs<NetworkResult.Failure.Timeout>(connectTimeout.get<String>("a"))
    }

    @Test
    fun otherExceptionsBecomeNetworkFailures() = runTest {
        val client = clientFor { throw IllegalStateException("offline") }

        val result = client.get<String>("a")

        assertIs<NetworkResult.Failure.Generic>(result)
    }

    @Test
    fun cancellationIsNotSwallowed() = runTest {
        val client = clientFor { throw CancellationException("cancelled") }

        assertFailsWith<CancellationException> {
            client.get<String>("a")
        }
    }

    @Test
    fun everyVerbFunctionSendsItsMethod() = runTest {
        val methods = mutableListOf<String>()
        val client = clientFor { request ->
            methods += request.method.value
            respond("", HttpStatusCode.OK)
        }

        client.get<Unit>("a")
        client.post<Unit>("a")
        client.put<Unit>("a")
        client.patch<Unit>("a")
        client.delete<Unit>("a")
        client.head("a")
        client.options<Unit>("a")

        assertEquals(HttpMethod.entries.map { it.name }, methods)
    }

    @Test
    fun resolveUrlHandlesSlashesAndEmptyPaths() {
        assertEquals("https://a.test/v1/x", resolveUrl("https://a.test/v1", "x"))
        assertEquals("https://a.test/v1/x", resolveUrl("https://a.test/v1/", "/x"))
        assertEquals("https://a.test/v1", resolveUrl("https://a.test/v1", ""))
        assertEquals("http://b.test/y", resolveUrl("https://a.test/v1", "http://b.test/y"))
    }
}
