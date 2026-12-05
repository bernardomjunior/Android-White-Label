package com.bernardo.whitelabel.core.networkmock

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * One mock file. See `core/network/README.md` for the format. A mock is identified by its file path.
 *
 * [method], [url], [headers], [queryParams] and [body] describe the request the mock answers.
 */
@Serializable
internal data class MockDefinition(
    val description: String? = null,
    val method: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val headersMatch: HeadersMatch = HeadersMatch.EXACT,
    val queryParams: Map<String, String> = emptyMap(),
    val body: JsonElement? = null,
    val bodyMatch: BodyMatch = BodyMatch.NONE,
    val response: MockResponse? = null,
    val scenario: MockScenario? = null,
    val failure: MockFailure? = null,
    val enabled: Boolean = true,
)

@Serializable
internal data class MockResponse(
    val statusCode: Int,
    val headers: Map<String, String> = emptyMap(),
    val body: JsonElement? = null,
    val delayMillis: Long = 0,
)

/** Stateful sequences. All scenarios start in [ScenarioStateStore.STARTED]. */
@Serializable
internal data class MockScenario(
    val name: String? = null,
    val requiredState: String? = null,
    val newState: String? = null,
)

/** A whole URL segment written as `{name}`. */
private val URL_PLACEHOLDER = Regex("""\{[^{}]+\}""")

internal fun isUrlPlaceholder(segment: String): Boolean = URL_PLACEHOLDER.matches(segment)

/** A URL with at least one `{name}` segment is a template; any other URL is matched exactly. */
internal val MockDefinition.isUrlTemplate: Boolean
    get() = url.split('/').any(::isUrlPlaceholder)

@Serializable
internal enum class HeadersMatch {
    @SerialName("exact") EXACT,
    @SerialName("regex") REGEX,
}

@Serializable
internal enum class BodyMatch {
    @SerialName("none") NONE,
    @SerialName("exact") EXACT,
    @SerialName("json-subset") JSON_SUBSET,
    @SerialName("regex") REGEX,
}

@Serializable
internal enum class MockFailure {
    @SerialName("timeout") TIMEOUT,
    @SerialName("no-connection") NO_CONNECTION,
    @SerialName("malformed-response") MALFORMED_RESPONSE,
}

/** A validated mock together with where it came from. */
internal data class LoadedMock(
    /** Path relative to `mocks/`, forward slashes. */
    val path: String,
    val definition: MockDefinition,
)
