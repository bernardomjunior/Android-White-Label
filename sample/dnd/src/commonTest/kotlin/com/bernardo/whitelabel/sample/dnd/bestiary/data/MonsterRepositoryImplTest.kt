package com.bernardo.whitelabel.sample.dnd.bestiary.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.reflect.KType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MonsterRepositoryImplTest {

    @Test
    fun listIsMappedAndFiltersAreSentAsQueryParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }
        val repository = MonsterRepositoryImpl(SrdApi(client))

        val result = repository.monsters(query = " gob ", challengeRating = 0.25)

        assertEquals(
            listOf(MonsterSummary("goblin", "Goblin"), MonsterSummary("lion", "Lion")),
            assertIs<DataResult.Success<List<MonsterSummary>>>(result).value,
        )
        val request = client.requests.single()
        assertEquals("/monsters", request.path)
        assertEquals(mapOf("name" to "gob", "challenge_rating" to "0.25"), request.queryParams)
    }

    @Test
    fun blankQueryAndNoFilterSendNoParams() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(LIST_JSON) }

        MonsterRepositoryImpl(SrdApi(client)).monsters(query = "", challengeRating = 1.0)

        assertEquals(mapOf("challenge_rating" to "1"), client.requests.single().queryParams)
    }

    @Test
    fun detailIsMapped() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(DETAIL_JSON) }

        val monster = assertIs<DataResult.Success<*>>(MonsterRepositoryImpl(SrdApi(client)).monster("lion"))
            .value as com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster

        assertEquals("/monsters/lion", client.requests.single().path)
        assertEquals("Lion", monster.name)
        assertEquals(12, monster.armorClass)
        assertEquals(1.0, monster.challengeRating)
        assertEquals(17, monster.abilityScores.strength)
        // The boolean "hover" flag is dropped; numbers become text.
        assertEquals(listOf("walk" to "50 ft.", "fly" to "30 ft."), monster.speeds)
        assertEquals(listOf("passive_perception" to "13"), monster.senses)
        assertEquals(listOf("Pack Tactics"), monster.specialAbilities.map { it.name })
        assertEquals(listOf("Bite"), monster.actions.map { it.name })
    }

    @Test
    fun failuresAreMappedToDataErrors() = runTest {
        val notFound = MonsterRepositoryImpl(SrdApi(FakeNetworkClient { FakeResponse.Status(404) }))
        val serverError = MonsterRepositoryImpl(SrdApi(FakeNetworkClient { FakeResponse.Status(500) }))
        val timeout = MonsterRepositoryImpl(SrdApi(FakeNetworkClient { FakeResponse.Timeout }))

        assertEquals(DataError.NotFound, assertIs<DataResult.Failure<DataError>>(notFound.monster("x")).error)
        assertEquals(DataError.Unexpected, assertIs<DataResult.Failure<DataError>>(serverError.monsters("", null)).error)
        assertEquals(DataError.Network, assertIs<DataResult.Failure<DataError>>(timeout.monsters("", null)).error)
    }

    private companion object {
        val LIST_JSON = """
            {"count":2,"results":[
              {"index":"goblin","name":"Goblin","url":"/api/2014/monsters/goblin"},
              {"index":"lion","name":"Lion","url":"/api/2014/monsters/lion"}
            ]}
        """.trimIndent()

        val DETAIL_JSON = """
            {"index":"lion","name":"Lion","size":"Large","type":"beast","alignment":"unaligned",
             "armor_class":[{"type":"dex","value":12}],"hit_points":26,"hit_dice":"4d10",
             "speed":{"walk":"50 ft.","fly":"30 ft.","hover":true},
             "strength":17,"dexterity":15,"constitution":13,"intelligence":3,"wisdom":12,"charisma":8,
             "senses":{"passive_perception":13},"languages":"","challenge_rating":1,"xp":200,
             "special_abilities":[{"name":"Pack Tactics","desc":"Advantage.","damage":[]}],
             "actions":[{"name":"Bite","desc":"Melee Weapon Attack.","attack_bonus":5}],
             "image":"/api/images/monsters/lion.png"}
        """.trimIndent()
    }
}

internal sealed interface FakeResponse {
    data class Ok(val body: String) : FakeResponse
    data class Status(val code: Int) : FakeResponse
    data object Timeout : FakeResponse
}

/** Answers every request with [respond] and decodes JSON bodies the way the real client does. */
internal class FakeNetworkClient(private val respond: (NetworkRequest) -> FakeResponse) : NetworkClient {

    val requests = mutableListOf<NetworkRequest>()
    private val json = Json { ignoreUnknownKeys = true }

    @Suppress("UNCHECKED_CAST")
    override suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T> {
        requests += request
        return when (val response = respond(request)) {
            is FakeResponse.Ok -> NetworkResult.Success(
                data = json.decodeFromString(serializer(responseType), response.body) as T,
                statusCode = 200,
                headers = emptyMap(),
            )
            is FakeResponse.Status -> NetworkResult.Failure.Http(response.code, null, emptyMap())
            FakeResponse.Timeout -> NetworkResult.Failure.Timeout(IllegalStateException("timeout"))
        }
    }
}
