package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.execute
import kotlinx.coroutines.test.runTest
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Runs the real flow (`initKoin`, mock engine, packaged sample mock files) on the JVM.
 *
 * The mock code and the mock files are part of the build only when `USE_MOCK_NETWORK=true`, so the
 * tests that need them do nothing otherwise (and one test checks the opposite case). Run them with
 * `USE_MOCK_NETWORK=true ./gradlew :sample:dnd:jvmTest`.
 */
class MockNetworkEndToEndTest {

    private val mockBuild = System.getenv("USE_MOCK_NETWORK").equals("true", ignoreCase = true)

    @AfterTest
    fun tearDown() = stopKoin()

    private fun client(): NetworkClient = initKoin(useMockNetwork = true).koin.get()

    private fun get(path: String, query: Map<String, String> = emptyMap()) =
        NetworkRequest(HttpMethod.GET, path, queryParams = query)

    @Test
    fun buildsWithoutMockSupportFailWithAClearMessage() {
        if (mockBuild) return

        val failure = runCatching { client() }.exceptionOrNull()

        val messages = generateSequence(failure) { it.cause }.mapNotNull { it.message }.toList()
        assertTrue(failure != null && messages.any { "USE_MOCK_NETWORK" in it }, "Unexpected failure: $failure")
    }

    @Test
    fun exactUserMockWinsOverTemplateAndOtherIdsAre404() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        assertEquals(200, assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/users/1"))).statusCode)
        assertEquals(404, assertIs<NetworkResult.Failure.Http>(client.execute<String>(get("/users/999"))).statusCode)
    }

    @Test
    fun activeUsersAreReadFromTheBodyFile() = runTest {
        if (!mockBuild) return@runTest

        val result = client().execute<String>(get("/users", mapOf("status" to "active")))

        assertTrue("Maria" in assertIs<NetworkResult.Success<String>>(result).data)
    }

    @Test
    fun sessionScenarioAnswers401ThenOk() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        assertEquals(401, assertIs<NetworkResult.Failure.Http>(client.execute<String>(get("/session"))).statusCode)
        assertEquals(200, assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/session"))).statusCode)
    }

    @Test
    fun slowEndpointTimesOut() = runTest {
        if (!mockBuild) return@runTest

        assertIs<NetworkResult.Failure.Timeout>(client().execute<String>(get("/slow")))
    }

    @Test
    fun dndMonsterListAndFilteredList() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        val all = assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/monsters"))).data
        val cr1 = assertIs<NetworkResult.Success<String>>(
            client.execute<String>(get("/monsters", mapOf("challenge_rating" to "1"))),
        ).data

        assertTrue("goblin" in all && "unknown-horror" in all)
        assertTrue("lion" in cr1 && "goblin" !in cr1)
    }

    @Test
    fun dndSpellListsAndDetails() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        val all = assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/spells"))).data
        val level3 = assertIs<NetworkResult.Success<String>>(
            client.execute<String>(get("/spells", mapOf("level" to "3"))),
        ).data

        assertTrue("fire-bolt" in all && "forgotten-spell" in all)
        assertTrue("fireball" in level3 && "fire-bolt" !in level3)
        assertTrue("bat guano" in assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/spells/fireball"))).data)
        assertTrue("cantrip" !in assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/spells/fire-bolt"))).data)
        assertEquals(404, assertIs<NetworkResult.Failure.Http>(client.execute<String>(get("/spells/forgotten-spell"))).statusCode)
    }

    @Test
    fun dndReferenceListsAndDetailsForEveryKind() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        suspend fun body(path: String) = assertIs<NetworkResult.Success<String>>(client.execute<String>(get(path))).data

        assertTrue("wizard" in body("/classes") && "Spellbook" in body("/classes/wizard"))
        assertTrue("halfling" in body("/races") && "Fey Ancestry" in body("/races/elf"))
        assertTrue("shield" in body("/equipment") && "two_handed_damage" in body("/equipment/longsword"))
        assertTrue("prone" in body("/conditions") && "can't see" in body("/conditions/blinded"))
        assertTrue("traps" in body("/rules") && "between-adventures" in body("/rules/adventuring"))
        assertTrue("**minutes**" in body("/rules/time"))
        listOf("/classes/bard", "/races/dwarf", "/equipment/dagger", "/conditions/prone", "/rules/traps").forEach { path ->
            assertEquals(404, assertIs<NetworkResult.Failure.Http>(client.execute<String>(get(path))).statusCode, path)
        }
    }

    @Test
    fun dndCharacterBuilderOptions() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        suspend fun body(path: String) = assertIs<NetworkResult.Success<String>>(client.execute<String>(get(path))).data

        assertTrue("acolyte" in body("/backgrounds"))
        assertTrue("skill-religion" in body("/backgrounds/acolyte"))
        assertTrue("skill-investigation" in body("/classes/wizard"))
        assertTrue("ability_bonuses" in body("/races/elf"))
        assertEquals(404, assertIs<NetworkResult.Failure.Http>(client.execute<String>(get("/backgrounds/sage"))).statusCode)
    }

    @Test
    fun dndMonsterDetailsNotFoundAndTimeout() = runTest {
        if (!mockBuild) return@runTest
        val client = client()

        assertTrue("Pack Tactics" in assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/monsters/lion"))).data)
        assertTrue("goblinoid" in assertIs<NetworkResult.Success<String>>(client.execute<String>(get("/monsters/goblin"))).data)
        assertEquals(404, assertIs<NetworkResult.Failure.Http>(client.execute<String>(get("/monsters/unknown-horror"))).statusCode)
        assertIs<NetworkResult.Failure.Timeout>(client.execute<String>(get("/monsters/tarrasque")))
    }
}
