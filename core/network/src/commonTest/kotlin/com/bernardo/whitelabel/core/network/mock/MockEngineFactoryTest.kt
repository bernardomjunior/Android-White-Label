package com.bernardo.whitelabel.core.network.mock

import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.execute
import com.bernardo.whitelabel.core.network.internal.KtorNetworkClient
import com.bernardo.whitelabel.core.network.internal.createHttpClient
import com.bernardo.whitelabel.core.network.jsonBody
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class MockEngineFactoryTest {

    @Serializable
    private data class User(val id: Int, val name: String)

    @Serializable
    private data class Login(val user: String)

    private fun clientFor(
        files: Map<String, String>,
        config: NetworkConfig = TestNetworkConfig(),
        logger: RecordingLogger = RecordingLogger(),
        scenarios: ScenarioStateStore = ScenarioStateStore(),
    ): NetworkClient {
        val repository = MockRepository(FakeMockFileSource(files), MockParser(), logger)
        val engine = MockEngineFactory(repository, scenarios, logger, config.baseUrl).create()
        return KtorNetworkClient(createHttpClient(engine, config, logger), config, emptyList(), Json { ignoreUnknownKeys = true })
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

        val result = client.execute<User>(NetworkRequest(HttpMethod.GET, "users/1"))

        val success = assertIs<NetworkResult.Success<User>>(result)
        assertEquals(User(1, "Jane"), success.data)
        assertEquals(listOf("yes"), success.headers["X-Mock"])
        assertEquals(listOf("application/json"), success.headers["Content-Type"])
    }

    @Test
    fun answersWithABodyFileFromANestedFolder() = runTest {
        val client = clientFor(
            mapOf(
                "a/b/c/list.json" to mockJson(url = "/users", response = """{ "statusCode": 200, "bodyFile": "../bodies/users.body.json" }"""),
                "a/b/bodies/users.body.json" to """[{"id":1,"name":"Jane"},{"id":2,"name":"John"}]""",
            ),
        )

        val result = client.execute<List<User>>(NetworkRequest(HttpMethod.GET, "/users"))

        assertEquals(listOf(User(1, "Jane"), User(2, "John")), assertIs<NetworkResult.Success<List<User>>>(result).data)
    }

    @Test
    fun stringBodiesAreSentAsText() = runTest {
        val client = clientFor(mapOf("health.json" to mockJson(url = "/health", response = """{ "statusCode": 200, "body": "OK" }""")))

        val success = assertIs<NetworkResult.Success<String>>(client.execute<String>(NetworkRequest(HttpMethod.GET, "health")))
        assertEquals("OK", success.data)
        assertEquals(listOf("text/plain"), success.headers["Content-Type"])
    }

    @Test
    fun nonSuccessStatusBecomesAnHttpFailure() = runTest {
        val client = clientFor(
            mapOf("missing.json" to mockJson(url = "/users/9", response = """{ "statusCode": 404, "body": { "error": "missing" } }""")),
        )

        val failure = assertIs<NetworkResult.Failure.Http>(client.execute<User>(NetworkRequest(HttpMethod.GET, "users/9")))
        assertEquals(404, failure.statusCode)
        assertEquals("""{"error":"missing"}""", failure.body)
    }

    @Test
    fun simulatedFailuresMapToTheMatchingFailureTypes() = runTest {
        fun failing(url: String, type: String) =
            """{ "schemaVersion": 1, "name": "$type", "request": { "method": "GET", "url": "$url" }, "failure": "$type" }"""

        val client = clientFor(
            mapOf(
                "timeout.json" to failing("/slow", "timeout"),
                "offline.json" to failing("/offline", "no-connection"),
                "malformed.json" to failing("/broken", "malformed-response"),
            ),
        )

        assertIs<NetworkResult.Failure.Timeout>(client.execute<User>(NetworkRequest(HttpMethod.GET, "slow")))
        assertIs<NetworkResult.Failure.Generic>(client.execute<User>(NetworkRequest(HttpMethod.GET, "offline")))
        assertIs<NetworkResult.Failure.Serialization>(client.execute<User>(NetworkRequest(HttpMethod.GET, "broken")))
    }

    @Test
    fun noMatchingMockIsAGenericFailureAndIsLogged() = runTest {
        val logger = RecordingLogger()
        val client = clientFor(mapOf("a.json" to mockJson(url = "/a")), logger = logger)

        val failure = assertIs<NetworkResult.Failure.Generic>(client.execute<String>(NetworkRequest(HttpMethod.GET, "x")))

        assertEquals("No mock found for GET /x", failure.cause.message)
        assertTrue(logger.warnings.any { it == "No mock found for GET /x" })
    }

    @Test
    fun ambiguousMocksAreAGenericFailureNamingBothFiles() = runTest {
        val client = clientFor(mapOf("one/a.json" to mockJson(url = "/a"), "two/a.json" to mockJson(url = "/a")))

        val failure = assertIs<NetworkResult.Failure.Generic>(client.execute<String>(NetworkRequest(HttpMethod.GET, "a")))

        assertTrue(failure.cause.message.orEmpty().contains("one/a.json, two/a.json"))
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

        val matching = client.execute<Unit>(
            NetworkRequest(
                method = HttpMethod.POST,
                path = "login",
                headers = mapOf("x-client" to "app"),
                queryParams = mapOf("v" to "2"),
                body = jsonBody(Login("jane")),
            ),
        )
        val otherUser = client.execute<Unit>(
            NetworkRequest(
                method = HttpMethod.POST,
                path = "login",
                headers = mapOf("X-Client" to "app"),
                queryParams = mapOf("v" to "2"),
                body = jsonBody(Login("john")),
            ),
        )

        assertEquals(204, assertIs<NetworkResult.Success<Unit>>(matching).statusCode)
        assertIs<NetworkResult.Failure.Generic>(otherUser)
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

        assertEquals(401, assertIs<NetworkResult.Failure.Http>(client.execute<String>(NetworkRequest(HttpMethod.GET, "me"))).statusCode)
        assertEquals("me", assertIs<NetworkResult.Success<String>>(client.execute<String>(NetworkRequest(HttpMethod.GET, "me"))).data)

        scenarios.reset()
        assertIs<NetworkResult.Failure.Http>(client.execute<String>(NetworkRequest(HttpMethod.GET, "me")))
    }

    @Test
    fun basePathOfStripsTheTrailingSlash() {
        assertEquals("/v1", basePathOf("https://api.example.com/v1/"))
        assertEquals("", basePathOf("https://api.example.com"))
        assertEquals("", basePathOf("https://api.example.com/"))
    }
}
