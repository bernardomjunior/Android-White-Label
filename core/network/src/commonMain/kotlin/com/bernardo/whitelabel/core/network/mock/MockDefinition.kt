package com.bernardo.whitelabel.core.network.mock

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** One mock file (format v1). See `spec.md` section 3.6.2 and `core/network/README.md`. */
@Serializable
internal data class MockDefinition(
    val schemaVersion: Int,
    val name: String,
    val description: String? = null,
    val request: MockRequest,
    val response: MockResponse? = null,
    val scenario: MockScenario? = null,
    val failure: MockFailure? = null,
    val enabled: Boolean = true,
)

@Serializable
internal data class MockRequest(
    val method: String,
    val url: String,
    val urlMatch: UrlMatch = UrlMatch.EXACT,
    val headers: Map<String, String> = emptyMap(),
    val headersMatch: HeadersMatch = HeadersMatch.EXACT,
    val queryParams: Map<String, String> = emptyMap(),
    val body: JsonElement? = null,
    val bodyMatch: BodyMatch = BodyMatch.NONE,
)

@Serializable
internal data class MockResponse(
    val statusCode: Int,
    val headers: Map<String, String> = emptyMap(),
    val body: JsonElement? = null,
    val bodyFile: String? = null,
    val delayMillis: Long = 0,
)

/** Stateful sequences. All scenarios start in [ScenarioStateStore.STARTED]. */
@Serializable
internal data class MockScenario(
    val name: String? = null,
    val requiredState: String? = null,
    val newState: String? = null,
)

@Serializable
internal enum class UrlMatch {
    @SerialName("exact") EXACT,
    @SerialName("prefix") PREFIX,
    @SerialName("regex") REGEX,
    @SerialName("template") TEMPLATE,
}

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
    /** `response.bodyFile` resolved to a path relative to `mocks/`, or `null`. */
    val bodyFilePath: String?,
)
