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
        headers: Map<String, List<String>> = emptyMap(),
        body: String? = null,
    ) = MockRequestSnapshot(
        method = method,
        url = "$BASE$path",
        queryParams = query,
        headers = headers,
        body = body,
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
    fun prefixRegexAndTemplateUrls() {
        val prefix = mock("prefix.json", mockJson(url = "$BASE/files/", extraRequest = """"urlMatch": "prefix""""))
        val regex = mock("regex.json", mockJson(url = """$BASE/orders/\\d+""", extraRequest = """"urlMatch": "regex""""))
        val template = mock("template.json", mockJson(url = "$BASE/users/{id}/posts", extraRequest = """"urlMatch": "template""""))

        assertFound(prefix, match(request("/files/a/b.png"), prefix))
        assertFound(regex, match(request("/orders/42"), regex))
        assertIs<MockMatch.NotFound>(match(request("/orders/abc"), regex))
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
    fun headersAreCaseInsensitiveAndSupportRegex() {
        val exact = mock("exact.json", mockJson(extraRequest = """"headers": { "X-Client": "app" }"""))
        val regex = mock(
            "regex.json",
            mockJson(extraRequest = """"headers": { "Authorization": "Bearer .+" }, "headersMatch": "regex""""),
        )

        assertFound(exact, match(request(headers = mapOf("x-client" to listOf("app"))), exact))
        assertIs<MockMatch.NotFound>(match(request(headers = mapOf("X-Client" to listOf("web"))), exact))
        assertIs<MockMatch.NotFound>(match(request(), exact))
        assertFound(regex, match(request(headers = mapOf("authorization" to listOf("Bearer abc"))), regex))
        assertIs<MockMatch.NotFound>(match(request(headers = mapOf("Authorization" to listOf("Basic abc"))), regex))
    }

    @Test
    fun declaredQueryParamsMustBePresentExtraOnesAreIgnored() {
        val paged = mock("paged.json", mockJson(extraRequest = """"queryParams": { "page": "2" }"""))

        assertFound(paged, match(request(query = mapOf("page" to listOf("2"), "size" to listOf("10"))), paged))
        assertIs<MockMatch.NotFound>(match(request(query = mapOf("page" to listOf("1"))), paged))
        assertIs<MockMatch.NotFound>(match(request(), paged))
    }

    @Test
    fun bodyMatchModes() {
        val exactJson = mock("exact.json", mockJson(method = "POST", extraRequest = """"body": { "a": 1, "b": [1, 2] }, "bodyMatch": "exact""""))
        val exactText = mock("text.json", mockJson(method = "POST", extraRequest = """"body": "hello", "bodyMatch": "exact""""))
        val subset = mock("subset.json", mockJson(method = "POST", extraRequest = """"body": { "user": { "name": "Jane" } }, "bodyMatch": "json-subset""""))
        val regex = mock("regex.json", mockJson(method = "POST", extraRequest = """"body": ".*token=\\w+.*", "bodyMatch": "regex""""))

        assertFound(exactJson, match(request(method = "POST", body = """{"b":[1,2],"a":1}"""), exactJson))
        assertIs<MockMatch.NotFound>(match(request(method = "POST", body = """{"a":1,"b":[1,2],"c":3}"""), exactJson))
        assertFound(exactText, match(request(method = "POST", body = "hello"), exactText))
        assertFound(subset, match(request(method = "POST", body = """{"user":{"name":"Jane","age":3},"x":1}"""), subset))
        assertIs<MockMatch.NotFound>(match(request(method = "POST", body = """{"user":{"name":"John"}}"""), subset))
        assertIs<MockMatch.NotFound>(match(request(method = "POST", body = "not json"), subset))
        assertIs<MockMatch.NotFound>(match(request(method = "POST"), subset))
        assertFound(regex, match(request(method = "POST", body = "a=1&token=abc"), regex))
    }

    @Test
    fun mostSpecificUrlModeWins() {
        val exact = mock("exact.json", mockJson(url = "$BASE/users/1"))
        val template = mock("template.json", mockJson(url = "$BASE/users/{id}", extraRequest = """"urlMatch": "template""""))
        val prefix = mock("prefix.json", mockJson(url = "$BASE/users", extraRequest = """"urlMatch": "prefix""""))
        val regex = mock("regex.json", mockJson(url = "$BASE/users/.*", extraRequest = """"urlMatch": "regex""""))

        assertFound(exact, match(request("/users/1"), regex, prefix, template, exact))
        assertFound(template, match(request("/users/2"), regex, prefix, template))
        assertFound(prefix, match(request("/users/2"), regex, prefix))
    }

    @Test
    fun moreConstraintsWinWithTheSameUrlMode() {
        val plain = mock("plain.json", mockJson())
        val withHeader = mock("header.json", mockJson(extraRequest = """"headers": { "X-A": "1" }"""))

        assertFound(withHeader, match(request(headers = mapOf("X-A" to listOf("1"))), plain, withHeader))
        assertFound(plain, match(request(), plain, withHeader))
    }

    @Test
    fun equallySpecificMocksAreAmbiguous() {
        val first = mock("a/mock.json", mockJson(name = "first"))
        val second = mock("b/mock.json", mockJson(name = "second"))

        val result = assertIs<MockMatch.Ambiguous>(match(request(), first, second))
        assertEquals(listOf("a/mock.json", "b/mock.json"), result.mocks.map { it.path })
    }

    @Test
    fun disabledMocksNeverMatch() {
        val disabled = mock("off.json", mockJson(extra = """"enabled": false"""))

        assertIs<MockMatch.NotFound>(match(request(), disabled))
    }

    @Test
    fun requiredScenarioStateIsChecked() {
        val first = mock("first.json", mockJson(name = "401", response = """{ "statusCode": 401 }""", extra = """"scenario": { "name": "login", "newState": "authed" }"""))
        val second = mock("second.json", mockJson(name = "200", extra = """"scenario": { "name": "login", "requiredState": "authed" }"""))

        assertFound(first, match(request(), first, second, state = ScenarioStateStore.STARTED))
        assertFound(second, match(request(), first, second, state = "authed"))
    }
}
