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

    private fun clientFor(
        files: Map<String, String>,
        logger: RecordingLogger = RecordingLogger(),
        scenarios: ScenarioStateStore = ScenarioStateStore(),
    ): HttpClient {
        val repository = MockRepository(FakeMockFileSource(files), MockParser(), logger)
        return HttpClient(MockEngineFactory(repository, scenarios, logger).create())
    }

    @Test
    fun answersWithAnInlineJsonBody() = runTest {
        val client = clientFor(
            mapOf(
                "users/get-user.json" to mockJson(
                    url = "$BASE/users/{id}",
                    response = """{ "statusCode": 200, "headers": { "X-Mock": "yes" }, "body": { "id": 1, "name": "Jane" } }""",
                ),
            ),
        )

        val response = client.get("$BASE/users/1")

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("""{"id":1,"name":"Jane"}""", response.bodyAsText())
        assertEquals("yes", response.headers["X-Mock"])
        assertEquals("application/json", response.headers[HttpHeaders.ContentType])
    }

    @Test
    fun stringBodiesAreSentAsText() = runTest {
        val client = clientFor(mapOf("health.json" to mockJson(url = "$BASE/health", response = """{ "statusCode": 200, "body": "OK" }""")))

        val response = client.get("$BASE/health")

        assertEquals("OK", response.bodyAsText())
        assertEquals("text/plain", response.headers[HttpHeaders.ContentType])
    }

    @Test
    fun nonSuccessStatusIsReturnedAsIs() = runTest {
        val client = clientFor(
            mapOf("missing.json" to mockJson(url = "$BASE/users/9", response = """{ "statusCode": 404, "body": { "error": "missing" } }""")),
        )

        val response = client.get("$BASE/users/9")

        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals("""{"error":"missing"}""", response.bodyAsText())
    }

    @Test
    fun simulatedFailures() = runTest {
        fun failing(url: String, type: String) =
            """{ "name": "$type", "request": { "method": "GET", "url": "$BASE$url" }, "failure": "$type" }"""

        val client = clientFor(
            mapOf(
                "timeout.json" to failing("/slow", "timeout"),
                "offline.json" to failing("/offline", "no-connection"),
                "malformed.json" to failing("/broken", "malformed-response"),
            ),
        )

        assertFailsWith<HttpRequestTimeoutException> { client.get("$BASE/slow") }
        assertFailsWith<MockNoConnectionException> { client.get("$BASE/offline") }
        assertEquals("{ this is not valid json", client.get("$BASE/broken").bodyAsText())
    }

    @Test
    fun noMatchingMockAnswersWithTheDefaultErrorAndIsLogged() = runTest {
        val logger = RecordingLogger()
        val client = clientFor(mapOf("a.json" to mockJson(url = "$BASE/a")), logger = logger)

        val response = client.get("$BASE/x?page=2")

        val message = "Mock not available: no mock file matches GET $BASE/x?page=2. Add a .json file for this request under mocks/."
        assertEquals(HttpStatusCode.NotImplemented, response.status)
        assertEquals("application/json", response.headers[HttpHeaders.ContentType])
        assertEquals("""{"error":"mock_not_available","message":"$message"}""", response.bodyAsText())
        assertTrue(message in logger.warnings)
    }

    @Test
    fun equallySpecificMocksAlwaysAnswerWithTheFirstPathAndWarn() = runTest {
        val logger = RecordingLogger()
        val client = clientFor(
            mapOf(
                "two/a.json" to mockJson(url = "$BASE/a", response = """{ "statusCode": 200, "body": "two" }"""),
                "one/a.json" to mockJson(url = "$BASE/a", response = """{ "statusCode": 200, "body": "one" }"""),
            ),
            logger = logger,
        )

        repeat(3) { assertEquals("one", client.get("$BASE/a").bodyAsText()) }
        assertTrue(logger.warnings.any { "using one/a.json, ignoring two/a.json" in it })
    }

    @Test
    fun matchesOnQueryHeadersAndJsonBody() = runTest {
        val client = clientFor(
            mapOf(
                "login.json" to mockJson(
                    method = "POST",
                    url = "$BASE/login",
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

        suspend fun login(user: String) = client.post("$BASE/login") {
            header("x-client", "app")
            parameter("v", "2")
            contentType(ContentType.Application.Json)
            setBody("""{"user":"$user"}""")
        }

        assertEquals(HttpStatusCode.NoContent, login("jane").status)
        assertEquals(HttpStatusCode.NotImplemented, login("john").status)
    }

    @Test
    fun scenariosMoveFromOneResponseToTheNext() = runTest {
        val scenarios = ScenarioStateStore()
        val client = clientFor(
            mapOf(
                "login/first.json" to mockJson(
                    url = "$BASE/me",
                    response = """{ "statusCode": 401 }""",
                    extra = """"scenario": { "name": "login", "newState": "authed" }""",
                ),
                "login/second.json" to mockJson(
                    url = "$BASE/me",
                    response = """{ "statusCode": 200, "body": "me" }""",
                    extra = """"scenario": { "name": "login", "requiredState": "authed" }""",
                ),
            ),
            scenarios = scenarios,
        )

        assertEquals(HttpStatusCode.Unauthorized, client.get("$BASE/me").status)
        assertEquals("me", client.get("$BASE/me").bodyAsText())

        scenarios.reset()
        assertEquals(HttpStatusCode.Unauthorized, client.get("$BASE/me").status)
    }
}
