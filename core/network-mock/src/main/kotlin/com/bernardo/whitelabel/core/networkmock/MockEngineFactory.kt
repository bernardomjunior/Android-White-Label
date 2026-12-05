package com.bernardo.whitelabel.core.networkmock

import com.bernardo.whitelabel.core.common.logging.AppLogger
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Creates the Ktor engine that answers every call from mock files, for `:core:network`.
 *
 * @param listFiles every `.json` file under `mocks/`, as paths relative to it with forward slashes.
 * @param readFile the text of one of those files.
 * @param strict throw instead of skipping when a mock file is invalid (tests and CI).
 */
fun createMockEngine(
    listFiles: suspend () -> List<String>,
    readFile: suspend (path: String) -> String,
    logger: AppLogger,
    strict: Boolean = false,
): HttpClientEngine {
    val source = object : MockFileSource {
        override suspend fun listMockFiles(): List<String> = listFiles()
        override suspend fun read(path: String): String = readFile(path)
    }
    val repository = MockRepository(source, MockParser(), logger, strict)
    return MockEngineFactory(repository, ScenarioStateStore(), logger).create()
}

/** Simulated `no-connection` failure. Mapped to `NetworkResult.Failure.Generic`. */
internal class MockNoConnectionException(message: String) : IllegalStateException(message)

/** Builds the Ktor [MockEngine] that answers every call from [MockRepository]. */
internal class MockEngineFactory(
    private val repository: MockRepository,
    private val scenarios: ScenarioStateStore,
    private val logger: AppLogger,
) {

    fun create(): HttpClientEngine = MockEngine { request -> answer(request) }

    private suspend fun MockRequestHandleScope.answer(request: HttpRequestData): HttpResponseData {
        val snapshot = request.toSnapshot()
        val mocks = repository.mocks()

        val mock = scenarios.withStates { states ->
            when (val match = MockMatcher.match(snapshot, mocks, states::current)) {
                is MockMatch.Found -> match.mock.also { found ->
                    if (match.tied.isNotEmpty()) {
                        val ignored = match.tied.joinToString { it.path }
                        logger.warn(TAG, "Several mocks match $snapshot equally: using ${found.path}, ignoring $ignored")
                    }
                    val scenario = found.definition.scenario
                    val name = scenario?.name
                    val newState = scenario?.newState
                    if (name != null && newState != null) states.move(name, newState)
                }
                MockMatch.NotFound -> null
            }
        } ?: return respondMockNotAvailable(request)
        logger.debug(TAG, "$snapshot answered by '${mock.definition.name}' (${mock.path})")

        val response = mock.definition.response
        if (response != null && response.delayMillis > 0) delay(response.delayMillis)

        when (mock.definition.failure) {
            MockFailure.TIMEOUT -> throw HttpRequestTimeoutException(request.url.toString(), null)
            MockFailure.NO_CONNECTION -> throw MockNoConnectionException("Simulated no connection for $snapshot")
            MockFailure.MALFORMED_RESPONSE -> return respond(
                content = MALFORMED_BODY,
                status = HttpStatusCode.fromValue(response?.statusCode ?: HttpStatusCode.OK.value),
                headers = headersOf(HttpHeaders.ContentType, JSON_CONTENT_TYPE),
            )
            null -> Unit
        }

        // The parser guarantees a response when there is no failure.
        val definedResponse = checkNotNull(response) { "Mock ${mock.path} has no response" }
        val (content, defaultContentType) = bodyOf(definedResponse)
        val headers = definedResponse.headers.mapValues { listOf(it.value) }.toMutableMap()
        if (defaultContentType != null && headers.keys.none { it.equals(HttpHeaders.ContentType, ignoreCase = true) }) {
            headers[HttpHeaders.ContentType] = listOf(defaultContentType)
        }

        return respond(
            content = content,
            status = HttpStatusCode.fromValue(definedResponse.statusCode),
            headers = io.ktor.http.headers { headers.forEach { (name, values) -> appendAll(name, values) } },
        )
    }

    /** The default answer for a request that no mock file matches. */
    private fun MockRequestHandleScope.respondMockNotAvailable(request: HttpRequestData): HttpResponseData {
        val message = "Mock not available: no mock file matches ${request.method.value} ${request.url}. " +
            "Add a .json file for this request under mocks/."
        logger.warn(TAG, message)
        val body = buildJsonObject {
            put("error", MOCK_NOT_AVAILABLE_ERROR)
            put("message", message)
        }
        return respond(
            content = Json.encodeToString(JsonElement.serializer(), body),
            status = HttpStatusCode.NotImplemented,
            headers = headersOf(HttpHeaders.ContentType, JSON_CONTENT_TYPE),
        )
    }

    /** Returns the body text and the content type to use when the mock does not declare one. */
    private fun bodyOf(response: MockResponse): Pair<String, String?> =
        when (val body = response.body) {
            null -> "" to null
            is JsonPrimitive if body.isString -> body.content to TEXT_CONTENT_TYPE
            is JsonObject, is JsonArray -> Json.encodeToString(JsonElement.serializer(), body) to JSON_CONTENT_TYPE
            else -> body.toString() to JSON_CONTENT_TYPE
        }

    private companion object {
        const val TAG = "MockEngine"
        const val JSON_CONTENT_TYPE = "application/json"
        const val TEXT_CONTENT_TYPE = "text/plain"
        const val MOCK_NOT_AVAILABLE_ERROR = "mock_not_available"
        const val MALFORMED_BODY = "{ this is not valid json"
    }
}

/** Converts a Ktor request into the library-independent [MockRequestSnapshot]. */
internal fun HttpRequestData.toSnapshot(): MockRequestSnapshot {
    val requestHeaders = headers.entries().associate { (name, values) -> name to values }.toMutableMap()
    body.contentType?.let { requestHeaders.putIfAbsent(HttpHeaders.ContentType, listOf(it.toString())) }

    return MockRequestSnapshot(
        method = method.value,
        url = url.toString().substringBefore('?').substringBefore('#'),
        queryParams = url.parameters.entries().associate { (name, values) -> name to values },
        headers = requestHeaders,
        body = (body as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString(),
    )
}
