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
import io.ktor.http.Url
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Creates the Ktor engine that answers every call from mock files, for `:core:network`.
 *
 * @param listFiles every `.json` file under `mocks/`, as paths relative to it with forward slashes.
 * @param readFile the text of one of those files.
 * @param baseUrl the network base URL; its path is removed before matching `request.url`.
 * @param strict throw instead of skipping when a mock file is invalid (tests and CI).
 */
fun createMockEngine(
    listFiles: suspend () -> List<String>,
    readFile: suspend (path: String) -> String,
    logger: AppLogger,
    baseUrl: String,
    strict: Boolean = false,
): HttpClientEngine {
    val source = object : MockFileSource {
        override suspend fun listMockFiles(): List<String> = listFiles()
        override suspend fun read(path: String): String = readFile(path)
    }
    val repository = MockRepository(source, MockParser(), logger, strict)
    return MockEngineFactory(repository, ScenarioStateStore(), logger, baseUrl).create()
}

/** No mock matched the request, or several matched equally. Mapped to `NetworkResult.Failure.Generic`. */
internal class MockNotFoundException(message: String) : IllegalStateException(message)

/** Simulated `no-connection` failure. Mapped to `NetworkResult.Failure.Generic`. */
internal class MockNoConnectionException(message: String) : IllegalStateException(message)

/** Builds the Ktor [MockEngine] that answers every call from [MockRepository]. */
internal class MockEngineFactory(
    private val repository: MockRepository,
    private val scenarios: ScenarioStateStore,
    private val logger: AppLogger,
    baseUrl: String,
) {

    private val basePath = basePathOf(baseUrl)

    fun create(): HttpClientEngine = MockEngine { request -> answer(request) }

    private suspend fun MockRequestHandleScope.answer(request: HttpRequestData): HttpResponseData {
        val snapshot = request.toSnapshot(basePath)
        val mocks = repository.mocks()

        val mock = scenarios.withStates { states ->
            when (val match = MockMatcher.match(snapshot, mocks, states::current)) {
                is MockMatch.Found -> match.mock.also { found ->
                    val scenario = found.definition.scenario
                    val name = scenario?.name
                    val newState = scenario?.newState
                    if (name != null && newState != null) states.move(name, newState)
                }
                is MockMatch.Ambiguous -> throw MockNotFoundException(
                    "Several mocks match $snapshot equally: ${match.mocks.joinToString { it.path }}",
                )
                MockMatch.NotFound -> throw MockNotFoundException("No mock found for $snapshot")
                    .also { logger.warn(TAG, it.message.orEmpty()) }
            }
        }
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
        val definedResponse = response ?: throw MockNotFoundException("Mock ${mock.path} has no response")
        val (content, defaultContentType) = bodyOf(mock, definedResponse)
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

    /** Returns the body text and the content type to use when the mock does not declare one. */
    private suspend fun bodyOf(mock: LoadedMock, response: MockResponse): Pair<String, String?> {
        val bodyFile = mock.bodyFilePath
        if (bodyFile != null) return repository.readBody(bodyFile) to JSON_CONTENT_TYPE
        return when (val body = response.body) {
            null -> "" to null
            is JsonPrimitive if body.isString -> body.content to TEXT_CONTENT_TYPE
            is JsonObject, is JsonArray -> Json.encodeToString(JsonElement.serializer(), body) to JSON_CONTENT_TYPE
            else -> body.toString() to JSON_CONTENT_TYPE
        }
    }

    private companion object {
        const val TAG = "MockEngine"
        const val JSON_CONTENT_TYPE = "application/json"
        const val TEXT_CONTENT_TYPE = "text/plain"
        const val MALFORMED_BODY = "{ this is not valid json"
    }
}

/** Path of [baseUrl] without the trailing slash, for example `/v1`, or empty. */
internal fun basePathOf(baseUrl: String): String =
    runCatching { Url(baseUrl).encodedPath }.getOrDefault("").trimEnd('/')

/** Converts a Ktor request into the library-independent [MockRequestSnapshot]. */
internal fun HttpRequestData.toSnapshot(basePath: String): MockRequestSnapshot {
    val fullPath = url.encodedPath.ifEmpty { "/" }
    val relativePath = when {
        basePath.isEmpty() -> fullPath
        fullPath == basePath -> "/"
        fullPath.startsWith("$basePath/") -> fullPath.removePrefix(basePath)
        else -> fullPath
    }

    val requestHeaders = headers.entries().associate { (name, values) -> name to values }.toMutableMap()
    body.contentType?.let { requestHeaders.putIfAbsent(HttpHeaders.ContentType, listOf(it.toString())) }

    return MockRequestSnapshot(
        method = method.value,
        url = url.toString().substringBefore('?').substringBefore('#'),
        path = relativePath,
        queryParams = url.parameters.entries().associate { (name, values) -> name to values },
        headers = requestHeaders,
        body = (body as? OutgoingContent.ByteArrayContent)?.bytes()?.decodeToString(),
    )
}
