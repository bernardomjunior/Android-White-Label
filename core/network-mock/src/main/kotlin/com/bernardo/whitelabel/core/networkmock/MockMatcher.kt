package com.bernardo.whitelabel.core.networkmock

/** The parts of an outgoing request that mocks can match on. Independent from Ktor. */
internal data class MockRequestSnapshot(
    val method: String,
    /** Full URL without query string or fragment. */
    val url: String,
    val queryParams: Map<String, List<String>> = emptyMap(),
) {
    override fun toString(): String = "$method $url"
}

internal sealed interface MockMatch {
    /** @property tied other mocks that matched with the same specificity and lost on file path order. */
    data class Found(val mock: LoadedMock, val tied: List<LoadedMock> = emptyList()) : MockMatch
    data object NotFound : MockMatch
}

/** Pure matching: `(request, mocks, scenario states) -> mock`. See the matching rules in `core/network/README.md`. */
internal object MockMatcher {

    /**
     * The result never depends on the order of [mocks]: the most specific candidate wins, and a tie
     * goes to the first file path in alphabetical order.
     *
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
        val best = candidates.filter { specificity(it.definition) == topScore }.sortedBy { it.path }
        return MockMatch.Found(mock = best.first(), tied = best.drop(1))
    }

    internal fun matches(
        request: MockRequestSnapshot,
        mock: MockDefinition,
        scenarioState: (String) -> String,
    ): Boolean =
        mock.method.equals(request.method, ignoreCase = true) &&
            urlMatches(request, mock) &&
            queryMatches(request.queryParams, mock.queryParams) &&
            scenarioMatches(mock.scenario, scenarioState)

    /** Higher wins: URL kind first (exact > template), then number of constraints. */
    private fun specificity(mock: MockDefinition): Int {
        val urlRank = if (mock.isUrlTemplate) 1 else 2
        val constraints = mock.queryParams.size +
            (if (mock.scenario?.requiredState != null) 1 else 0)
        return urlRank * URL_RANK_WEIGHT + constraints
    }

    /** Larger than any realistic number of constraints, so the URL kind always dominates. */
    private const val URL_RANK_WEIGHT = 10_000

    private fun urlMatches(request: MockRequestSnapshot, expected: MockDefinition): Boolean =
        if (expected.isUrlTemplate) templateMatches(expected.url, request.url) else request.url == expected.url

    /** `.../users/{id}` matches `.../users/42`: each `{name}` stands for exactly one non-empty segment. */
    private fun templateMatches(template: String, actual: String): Boolean {
        val expectedSegments = template.split('/')
        val actualSegments = actual.split('/')
        if (expectedSegments.size != actualSegments.size) return false
        return expectedSegments.zip(actualSegments).all { (expected, value) ->
            if (isUrlPlaceholder(expected)) value.isNotEmpty() else expected == value
        }
    }

    private fun queryMatches(actual: Map<String, List<String>>, expected: Map<String, String>): Boolean =
        expected.all { (name, value) -> actual[name].orEmpty().contains(value) }

    private fun scenarioMatches(scenario: MockScenario?, scenarioState: (String) -> String): Boolean {
        val name = scenario?.name ?: return true
        val required = scenario.requiredState ?: return true
        return scenarioState(name) == required
    }
}
