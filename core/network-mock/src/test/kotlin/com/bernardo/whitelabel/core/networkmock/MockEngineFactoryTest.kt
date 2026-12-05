package com.bernardo.whitelabel.core.networkmock

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Exercises the engine through a plain Ktor client, the way `:core:network` uses it. */
class MockEngineFactoryTest {

    private val base = "https://api.example.com/v1"

    private fun clientFor(
        files: Map<String, String>,
        logger: RecordingLogger = RecordingLogger(),
        scenarios: ScenarioStateStore = ScenarioStateStore(),
    ): HttpClient {
        val repository = MockRepository(FakeMockFileSource(files), MockParser(), logger)
        return HttpClient(MockEngineFactory(repository, scenarios, logger, base).create())
    }

    @Test
    fun answersWithAnInlineJsonBodyRelativeToTheBasePath() = runTest {
        val client = clientFor(
            mapOf(
                "users/get-user.json" to mockJson(
                    url = "/users/{id}",
                    extraRequest = """"urlMatch": "template"""",
                    response = """{ "statusCode": 200, "headers": { "X-Mock": "yes" }, "body": { "id": 1, "name": "Jane" } }""",
                ),
            ),
        )

        val response = client.get("$base/users/1")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("""{"id":1,"name":"Jane"}""", response.bodyAsText())
        assertEquals("yes", response.headers["X-Mock"])
        assertEquals("application/json", response.headers[HttpHeaders.ContentType])
    }

    @Test
    fun answersWithABodyFileFromANestedFolder() = runTest {
        val client = clientFor(
            mapOf(
                "a/b/c/list.json" to mockJson(url = "/users", response = """{ "statusCode": 200, "bodyFile": "../bodies/users.body.json" }"""),
                "a/b/bodies/users.body.json" to """[{"id":1,"name":"Jane"},{"id":2,"name":"John"}]""",
            ),
        )

        assertEquals("""[{"id":1,"name":"Jane"},{"id":2,"name":"John"}]""", client.get("$base/users").bodyAsText())
    }

    @Test
    fun stringBodiesAreSentAsText() = runTest {
        val client = clientFor(mapOf("health.json" to mockJson(url = "/health", response = """{ "statusCode": 200, "body": "OK" }""")))

        val response = client.get("$base/health")

        assertEquals("OK", response.bodyAsText())
        assertEquals("text/plain", response.headers[HttpHeaders.ContentType])
    }

    @Test
    fun nonSuccessStatusIsReturnedAsIs() = runTest {
        val client = clientFor(
            mapOf("missing.json" to mockJson(url = "/users/9", response = """{ "statusCode": 404, "body": { "error": "missing" } }""")),
        )

        val response = client.get("$base/users/9")

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals("""{"error":"missing"}""", response.bodyAsText())
    }

    @Test
    fun simulatedFailures() = runTest {
        fun failing(url: String, type: String) =
            """{ "schemaVersion": 1, "name": "$type", "request": { "method": "GET", "url": "$url" }, "failure": "$type" }"""

        val client = clientFor(
            mapOf(
                "timeout.json" to failing("/slow", "timeout"),
                "offline.json" to failing("/offline", "no-connection"),
                "malformed.json" to failing("/broken", "malformed-response"),
            ),
        )

        assertFailsWith<HttpRequestTimeoutException> { client.get("$base/slow") }
        assertFailsWith<MockNoConnectionException> { client.get("$base/offline") }
        assertEquals("{ this is not valid json", client.get("$base/broken").bodyAsText())
    }

    @Test
    fun noMatchingMockFailsAndIsLogged() = runTest {
        val logger = RecordingLogger()
        val client = clientFor(mapOf("a.json" to mockJson(url = "/a")), logger = logger)

        val failure = assertFailsWith<MockNotFoundException> { client.get("$base/x") }

        assertEquals("No mock found for GET /x", failure.message)
        assertTrue(logger.warnings.any { it == "No mock found for GET /x" })
    }

    @Test
    fun ambiguousMocksFailNamingBothFiles() = runTest {
        val client = clientFor(mapOf("one/a.json" to mockJson(url = "/a"), "two/a.json" to mockJson(url = "/a")))

        val failure = assertFailsWith<MockNotFoundException> { client.get("$base/a") }

        assertTrue(failure.message.orEmpty().contains("one/a.json, two/a.json"))
    }

    @Test
    fun matchesOnQueryHeadersAndJsonBody() = runTest {
        val client = clientFor(
            mapOf(
                "login.json" to mockJson(
                    method = "POST",
                    url = "/login",
                    extraRequest = """
                        "headers": { "X-Client": "app" },
                        "queryParams": { "v": "2" },
                        "body": { "user": "jane" },
                        "bodyMatch": "json-subset"
                    """.trimIndent(),
                    response = """{ "statusCode": 204 }""",
                ),
            ),
        )

        suspend fun login(user: String) = client.post("$base/login") {
            header("x-client", "app")
            parameter("v", "2")
            contentType(ContentType.Application.Json)
            setBody("""{"user":"$user"}""")
        }

        assertEquals(HttpStatusCode.NoContent, login("jane").status)
        assertFailsWith<MockNotFoundException> { login("john") }
    }

    @Test
    fun scenariosMoveFromOneResponseToTheNext() = runTest {
        val scenarios = ScenarioStateStore()
        val client = clientFor(
            mapOf(
                "login/first.json" to mockJson(
                    url = "/me",
                    response = """{ "statusCode": 401 }""",
                    extra = """"scenario": { "name": "login", "newState": "authed" }""",
                ),
                "login/second.json" to mockJson(
                    url = "/me",
                    response = """{ "statusCode": 200, "body": "me" }""",
                    extra = """"scenario": { "name": "login", "requiredState": "authed" }""",
                ),
            ),
            scenarios = scenarios,
        )

        assertEquals(HttpStatusCode.Unauthorized, client.get("$base/me").status)
        assertEquals("me", client.get("$base/me").bodyAsText())

        scenarios.reset()
        assertEquals(HttpStatusCode.Unauthorized, client.get("$base/me").status)
    }

    @Test
    fun basePathOfStripsTheTrailingSlash() {
        assertEquals("/v1", basePathOf("https://api.example.com/v1/"))
        assertEquals("", basePathOf("https://api.example.com"))
        assertEquals("", basePathOf("https://api.example.com/"))
    }
}
