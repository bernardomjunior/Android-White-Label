package com.bernardo.whitelabel.core.networkmock

import com.bernardo.whitelabel.core.common.result.DataResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MockMatcherTest {

    private val parser = MockParser()

    private fun mock(path: String, content: String): LoadedMock =
        assertIs<DataResult.Success<LoadedMock>>(parser.parse(path, content)).value

    private fun request(
        path: String = "/users",
        method: String = "GET",
        query: Map<String, List<String>> = emptyMap(),
    ) = MockRequestSnapshot(
        method = method,
        url = "$BASE$path",
        queryParams = query,
    )

    private fun match(request: MockRequestSnapshot, vararg mocks: LoadedMock, state: String = ScenarioStateStore.STARTED) =
        MockMatcher.match(request, mocks.toList()) { state }

    private fun assertFound(expected: LoadedMock, result: MockMatch) {
        assertEquals(expected, assertIs<MockMatch.Found>(result).mock)
    }

    @Test
    fun exactUrlAndMethod() {
        val get = mock("get.json", mockJson(url = "$BASE/users"))

        assertFound(get, match(request("/users"), get))
        assertIs<MockMatch.NotFound>(match(request("/users/1"), get))
        assertIs<MockMatch.NotFound>(match(request("/users", method = "POST"), get))
        assertFound(get, match(request("/users", method = "get"), get))
    }

    @Test
    fun urlsWithPlaceholdersAreTemplates() {
        val template = mock("template.json", mockJson(url = "$BASE/users/{id}/posts"))

        assertFound(template, match(request("/users/7/posts"), template))
        assertIs<MockMatch.NotFound>(match(request("/users/7"), template))
        assertIs<MockMatch.NotFound>(match(request("/users//posts"), template))
    }

    @Test
    fun urlsWithAnotherHostDoNotMatch() {
        val other = mock("other.json", mockJson(url = "https://other.example.org/v1/users"))

        assertIs<MockMatch.NotFound>(match(request("/users"), other))
    }

    @Test
    fun declaredQueryParamsMustBePresentExtraOnesAreIgnored() {
        val paged = mock("paged.json", mockJson(extraRequest = """"queryParams": { "page": "2" }"""))

        assertFound(paged, match(request(query = mapOf("page" to listOf("2"), "size" to listOf("10"))), paged))
        assertIs<MockMatch.NotFound>(match(request(query = mapOf("page" to listOf("1"))), paged))
        assertIs<MockMatch.NotFound>(match(request(), paged))
    }

    @Test
    fun exactUrlsWinOverTemplates() {
        val exact = mock("exact.json", mockJson(url = "$BASE/users/1"))
        val template = mock("template.json", mockJson(url = "$BASE/users/{id}"))

        assertFound(exact, match(request("/users/1"), template, exact))
        assertFound(template, match(request("/users/2"), template, exact))
    }

    @Test
    fun moreConstraintsWinWithTheSameUrlKind() {
        val plain = mock("plain.json", mockJson())
        val withQuery = mock("query.json", mockJson(extraRequest = """"queryParams": { "page": "1" }"""))

        assertFound(withQuery, match(request(query = mapOf("page" to listOf("1"))), plain, withQuery))
        assertFound(plain, match(request(), plain, withQuery))
    }

    @Test
    fun equallySpecificMocksResolveByPathWhateverTheOrder() {
        val first = mock("a/mock.json", mockJson())
        val second = mock("b/mock.json", mockJson())
        val expected = MockMatch.Found(mock = first, tied = listOf(second))

        assertEquals(expected, match(request(), first, second))
        assertEquals(expected, match(request(), second, first))
    }

    @Test
    fun disabledMocksNeverMatch() {
        val disabled = mock("off.json", mockJson(extra = """"enabled": false"""))

        assertIs<MockMatch.NotFound>(match(request(), disabled))
    }

    @Test
    fun requiredScenarioStateIsChecked() {
        val first = mock("first.json", mockJson(response = """{ "statusCode": 401 }""", extra = """"scenario": { "name": "login", "newState": "authed" }"""))
        val second = mock("second.json", mockJson(extra = """"scenario": { "name": "login", "requiredState": "authed" }"""))

        assertFound(first, match(request(), first, second, state = ScenarioStateStore.STARTED))
        assertFound(second, match(request(), first, second, state = "authed"))
    }
}
