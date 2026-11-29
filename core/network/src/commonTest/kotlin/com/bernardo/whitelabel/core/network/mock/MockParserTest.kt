package com.bernardo.whitelabel.core.network.mock

import com.bernardo.whitelabel.core.common.result.DataResult
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MockParserTest {

    private val parser = MockParser()

    private fun parseOk(content: String, path: String = "users/get-user.json"): LoadedMock =
        assertIs<DataResult.Success<LoadedMock>>(parser.parse(path, content)).value

    private fun parseError(content: String, path: String = "users/get-user.json"): String =
        assertIs<DataResult.Failure<String>>(parser.parse(path, content)).error

    @Test
    fun parsesAFullFile() {
        val mock = parseOk(
            """
            {
              "schemaVersion": 1,
              "name": "Get user - success",
              "description": "Returns a user by id",
              "request": {
                "method": "GET",
                "url": "/users/{id}",
                "urlMatch": "template",
                "headers": { "Authorization": "Bearer .*" },
                "headersMatch": "regex",
                "queryParams": { "expand": "profile" },
                "body": null,
                "bodyMatch": "none"
              },
              "response": {
                "statusCode": 200,
                "headers": { "Content-Type": "application/json" },
                "body": { "id": "1", "name": "Jane" },
                "bodyFile": null,
                "delayMillis": 300
              },
              "scenario": { "name": null, "requiredState": null, "newState": null },
              "failure": null,
              "enabled": true
            }
            """.trimIndent(),
        )

        val definition = mock.definition
        assertEquals("Get user - success", definition.name)
        assertEquals(UrlMatch.TEMPLATE, definition.request.urlMatch)
        assertEquals(HeadersMatch.REGEX, definition.request.headersMatch)
        assertEquals(mapOf("expand" to "profile"), definition.request.queryParams)
        assertEquals(300, definition.response?.delayMillis)
        assertEquals(
            buildJsonObject {
                put("id", "1")
                put("name", "Jane")
            },
            definition.response?.body,
        )
        assertNull(mock.bodyFilePath)
    }

    @Test
    fun appliesDefaultsToAMinimalFile() {
        val definition = parseOk(mockJson()).definition

        assertEquals(UrlMatch.EXACT, definition.request.urlMatch)
        assertEquals(HeadersMatch.EXACT, definition.request.headersMatch)
        assertEquals(BodyMatch.NONE, definition.request.bodyMatch)
        assertTrue(definition.enabled)
        assertNull(definition.failure)
        assertEquals(0, definition.response?.delayMillis)
    }

    @Test
    fun parsesEnumsWrittenWithDashes() {
        val definition = parseOk(
            mockJson(
                extraRequest = """"body": { "a": 1 }, "bodyMatch": "json-subset"""",
                extra = """"failure": "malformed-response"""",
            ),
        ).definition

        assertEquals(BodyMatch.JSON_SUBSET, definition.request.bodyMatch)
        assertEquals(MockFailure.MALFORMED_RESPONSE, definition.failure)
    }

    @Test
    fun aFailureMockDoesNotNeedAResponse() {
        val definition = parseOk(
            """{ "schemaVersion": 1, "name": "slow", "request": { "method": "GET", "url": "/slow" }, "failure": "timeout" }""",
        ).definition

        assertEquals(MockFailure.TIMEOUT, definition.failure)
        assertNull(definition.response)
    }

    @Test
    fun resolvesBodyFileRelativeToTheMockFolder() {
        val mock = parseOk(
            mockJson(response = """{ "statusCode": 200, "bodyFile": "../bodies/user.body.json" }"""),
            path = "api/users/get-user.json",
        )

        assertEquals("api/bodies/user.body.json", mock.bodyFilePath)
    }

    @Test
    fun rejectsBadJson() {
        assertTrue(parseError("{ not json").contains("not valid JSON"))
        assertTrue(parseError("[1, 2]").contains("JSON object"))
    }

    @Test
    fun rejectsMissingOrUnknownSchemaVersion() {
        assertTrue(parseError("""{ "name": "x" }""").contains("missing \"schemaVersion\""))
        assertTrue(parseError(mockJson().replace("\"schemaVersion\": 1", "\"schemaVersion\": 2")).contains("unsupported schemaVersion 2"))
        assertTrue(parseError(mockJson().replace("\"schemaVersion\": 1", "\"schemaVersion\": \"1\"")).contains("invalid \"schemaVersion\""))
    }

    @Test
    fun rejectsMissingRequiredFieldsAndUnknownKeys() {
        assertTrue(parseError("""{ "schemaVersion": 1, "request": { "method": "GET", "url": "/a" }, "response": { "statusCode": 200 } }""").contains("not a valid mock"))
        assertTrue(parseError("""{ "schemaVersion": 1, "name": "a", "request": { "method": "GET" }, "response": { "statusCode": 200 } }""").contains("not a valid mock"))
        assertTrue(parseError(mockJson(extra = """"statuscode": 200""")).contains("not a valid mock"))
        assertTrue(parseError(mockJson(extraRequest = """"urlMatch": "glob"""")).contains("not a valid mock"))
    }

    @Test
    fun rejectsInvalidValues() {
        assertTrue(parseError(mockJson(method = "FETCH")).contains("request.method"))
        assertTrue(parseError(mockJson(url = " ")).contains("request.url"))
        assertTrue(parseError(mockJson(response = """{ "statusCode": 42 }""")).contains("statusCode"))
        assertTrue(parseError(mockJson(response = """{ "statusCode": 200, "delayMillis": -1 }""")).contains("delayMillis"))
        assertTrue(
            parseError("""{ "schemaVersion": 1, "name": "a", "request": { "method": "GET", "url": "/a" } }""")
                .contains("\"response\" is required"),
        )
    }

    @Test
    fun rejectsInvalidRegexes() {
        assertTrue(parseError(mockJson(url = "/users/(", extraRequest = """"urlMatch": "regex"""")).contains("valid regex"))
        assertTrue(
            parseError(mockJson(extraRequest = """"headers": { "X-Id": "[" }, "headersMatch": "regex"""")).contains("X-Id"),
        )
        assertTrue(parseError(mockJson(extraRequest = """"body": { "a": 1 }, "bodyMatch": "regex"""")).contains("regex string"))
    }

    @Test
    fun bodyMatchNeedsABody() {
        assertTrue(parseError(mockJson(extraRequest = """"bodyMatch": "exact"""")).contains("needs \"request.body\""))
    }

    @Test
    fun rejectsBadBodyFiles() {
        assertTrue(
            parseError(mockJson(response = """{ "statusCode": 200, "body": "x", "bodyFile": "a.body.json" }"""))
                .contains("cannot both be set"),
        )
        assertTrue(parseError(mockJson(response = """{ "statusCode": 200, "bodyFile": "user.json" }""")).contains(".body.json"))
        assertTrue(
            parseError(mockJson(response = """{ "statusCode": 200, "bodyFile": "../../outside.body.json" }"""))
                .contains("outside mocks/"),
        )
    }

    @Test
    fun scenarioStatesNeedAName() {
        assertTrue(parseError(mockJson(extra = """"scenario": { "newState": "done" }""")).contains("scenario.name"))
    }

    @Test
    fun stringBodiesAreKeptAsStrings() {
        val definition = parseOk(mockJson(response = """{ "statusCode": 200, "body": "plain" }""")).definition

        assertEquals(JsonPrimitive("plain"), definition.response?.body)
    }
}
