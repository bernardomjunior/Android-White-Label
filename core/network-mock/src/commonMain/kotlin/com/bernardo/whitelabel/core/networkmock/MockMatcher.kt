package com.bernardo.whitelabel.core.networkmock

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** The parts of an outgoing request that mocks can match on. Independent from Ktor. */
internal data class MockRequestSnapshot(
    val method: String,
    /** Full URL without query string or fragment. */
    val url: String,
    /** Path relative to the base URL path, always starting with `/`. */
    val path: String,
    val queryParams: Map<String, List<String>> = emptyMap(),
    val headers: Map<String, List<String>> = emptyMap(),
    val body: String? = null,
) {
    override fun toString(): String = "$method $path"
}

internal sealed interface MockMatch {
    data class Found(val mock: LoadedMock) : MockMatch
    data object NotFound : MockMatch
    /** Several mocks match with the same specificity: a configuration error. */
    data class Ambiguous(val mocks: List<LoadedMock>) : MockMatch
}

/** Pure matching: `(request, mocks, scenario states) -> mock`. See the matching rules in `core/network/README.md`. */
internal object MockMatcher {

    private val json = Json

    /**
     * @param scenarioState returns the current state of a scenario by name.
     */
    fun match(
        request: MockRequestSnapshot,
        mocks: List<LoadedMock>,
        scenarioState: (String) -> String,
    ): MockMatch {
        val candidates = mocks.filter { it.definition.enabled && matches(request, it.definition, scenarioState) }
        if (candidates.isEmpty()) return MockMatch.NotFound

        val topScore = candidates.maxOf { specificity(it.definition) }
        val best = candidates.filter { specificity(it.definition) == topScore }
        return if (best.size == 1) MockMatch.Found(best.single()) else MockMatch.Ambiguous(best)
    }

    internal fun matches(
        request: MockRequestSnapshot,
        mock: MockDefinition,
        scenarioState: (String) -> String,
    ): Boolean {
        val expected = mock.request
        return expected.method.equals(request.method, ignoreCase = true) &&
            urlMatches(request, expected) &&
            headersMatch(request.headers, expected) &&
            queryMatches(request.queryParams, expected.queryParams) &&
            bodyMatches(request.body, expected) &&
            scenarioMatches(mock.scenario, scenarioState)
    }

    /** Higher wins: URL mode first (exact > template > prefix > regex), then number of constraints. */
    private fun specificity(mock: MockDefinition): Int {
        val request = mock.request
        val urlRank = when (request.urlMatch) {
            UrlMatch.EXACT -> 4
            UrlMatch.TEMPLATE -> 3
            UrlMatch.PREFIX -> 2
            UrlMatch.REGEX -> 1
        }
        val constraints = request.headers.size +
            request.queryParams.size +
            (if (request.bodyMatch != BodyMatch.NONE) 1 else 0) +
            (if (mock.scenario?.requiredState != null) 1 else 0)
        return urlRank * URL_RANK_WEIGHT + constraints
    }

    /** Larger than any realistic number of constraints, so the URL mode always dominates. */
    private const val URL_RANK_WEIGHT = 10_000

    private fun urlMatches(request: MockRequestSnapshot, expected: MockRequest): Boolean {
        val isAbsolute = expected.url.startsWith("http://", ignoreCase = true) ||
            expected.url.startsWith("https://", ignoreCase = true)
        val actual = if (isAbsolute) request.url else request.path
        return when (expected.urlMatch) {
            UrlMatch.EXACT -> actual == expected.url
            UrlMatch.PREFIX -> actual.startsWith(expected.url)
            UrlMatch.REGEX -> Regex(expected.url).matches(actual)
            UrlMatch.TEMPLATE -> templateMatches(expected.url, actual)
        }
    }

    /** `/users/{id}` matches `/users/42`: each `{name}` stands for exactly one non-empty segment. */
    private fun templateMatches(template: String, actual: String): Boolean {
        val expectedSegments = template.split('/')
        val actualSegments = actual.split('/')
        if (expectedSegments.size != actualSegments.size) return false
        return expectedSegments.zip(actualSegments).all { (expected, value) ->
            if (expected.startsWith("{") && expected.endsWith("}")) value.isNotEmpty() else expected == value
        }
    }

    private fun headersMatch(actual: Map<String, List<String>>, expected: MockRequest): Boolean =
        expected.headers.all { (name, expectedValue) ->
            val values = actual.entries.filter { it.key.equals(name, ignoreCase = true) }.flatMap { it.value }
            when (expected.headersMatch) {
                HeadersMatch.EXACT -> expectedValue in values
                HeadersMatch.REGEX -> Regex(expectedValue).let { regex -> values.any { regex.matches(it) } }
            }
        }

    private fun queryMatches(actual: Map<String, List<String>>, expected: Map<String, String>): Boolean =
        expected.all { (name, value) -> actual[name].orEmpty().contains(value) }

    private fun bodyMatches(actual: String?, expected: MockRequest): Boolean {
        val expectedBody = expected.body
        return when (expected.bodyMatch) {
            BodyMatch.NONE -> true
            BodyMatch.EXACT -> when {
                actual == null || expectedBody == null -> false
                expectedBody is JsonPrimitive && expectedBody.isString -> actual == expectedBody.content
                else -> parseOrNull(actual) == expectedBody
            }
            BodyMatch.JSON_SUBSET -> {
                val parsed = actual?.let(::parseOrNull)
                parsed != null && expectedBody != null && isSubset(expectedBody, parsed)
            }
            BodyMatch.REGEX -> {
                val pattern = (expectedBody as? JsonPrimitive)?.takeIf { it.isString }?.content
                actual != null && pattern != null && Regex(pattern).matches(actual)
            }
        }
    }

    /** Every field of [expected] must be present in [actual] with a matching value. Arrays must be equal. */
    private fun isSubset(expected: JsonElement, actual: JsonElement): Boolean = when (expected) {
        is JsonObject -> actual is JsonObject &&
            expected.all { (key, value) -> actual[key]?.let { isSubset(value, it) } ?: false }
        else -> expected == actual
    }

    private fun scenarioMatches(scenario: MockScenario?, scenarioState: (String) -> String): Boolean {
        val name = scenario?.name ?: return true
        val required = scenario.requiredState ?: return true
        return scenarioState(name) == required
    }

    private fun parseOrNull(text: String): JsonElement? = runCatching { json.parseToJsonElement(text) }.getOrNull()
}
