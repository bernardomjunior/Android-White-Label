package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.DndCacheConfig
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours

@Serializable
private data class Thing(val name: String)

class SrdApiTest {

    private val day = 24.hours.inWholeMilliseconds
    private var clock = 1_000L
    private val cache = FakeCachedResponseDao()
    private val offline = OfflineTracker()

    private fun api(client: FakeNetworkClient, config: DndCacheConfig = DndCacheConfig()) =
        testSrdApi(client, cache = cache, offline = offline, config = config, now = { clock })

    private suspend fun SrdApi.thing(): DataResult<Thing, DataError> = get<Thing>("/things/a", mapOf("b" to "2", "a" to "1"))

    private val key = "/things/a?a=1&b=2"

    @Test
    fun aSuccessIsReturnedAndCachedUnderAKeyWithSortedQuery() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"first"}""") }

        val result = api(client).thing()

        assertEquals(Thing("first"), assertIs<DataResult.Success<Thing>>(result).value)
        assertEquals("""{"name":"first"}""", cache.entries.getValue(key).body)
        assertEquals(clock, cache.entries.getValue(key).fetchedAt)
        assertFalse(offline.isOffline.value)
    }

    @Test
    fun aFreshCacheEntryIsUsedWithoutTheNetwork() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = CachedResponseEntity(key, """{"name":"cached"}""", fetchedAt = clock)
        clock += day - 1

        val result = api(client).thing()

        assertEquals(Thing("cached"), assertIs<DataResult.Success<Thing>>(result).value)
        assertEquals(0, client.requests.size)
    }

    @Test
    fun aStaleEntryIsRefreshedFromTheNetwork() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = CachedResponseEntity(key, """{"name":"cached"}""", fetchedAt = clock)
        clock += 8 * day

        val result = api(client).thing()

        assertEquals(Thing("network"), assertIs<DataResult.Success<Thing>>(result).value)
        assertEquals(clock, cache.entries.getValue(key).fetchedAt)
    }

    @Test
    fun withoutConnectionAStaleEntryIsServedAndTheAppIsOffline() = runTest {
        val client = FakeNetworkClient { FakeResponse.Timeout }
        cache.entries[key] = CachedResponseEntity(key, """{"name":"cached"}""", fetchedAt = clock)
        clock += 30 * day

        val result = api(client).thing()

        assertEquals(Thing("cached"), assertIs<DataResult.Success<Thing>>(result).value)
        assertTrue(offline.isOffline.value)
    }

    @Test
    fun withoutConnectionAndNoCacheItFailsWithNetworkAndIsOffline() = runTest {
        val result = api(FakeNetworkClient { FakeResponse.Timeout }).thing()

        assertEquals(DataError.Network, assertIs<DataResult.Failure<DataError>>(result).error)
        assertTrue(offline.isOffline.value)
    }

    @Test
    fun theNextSuccessClearsTheOfflineFlag() = runTest {
        var online = false
        val client = FakeNetworkClient { if (online) FakeResponse.Ok("""{"name":"x"}""") else FakeResponse.Timeout }
        val api = api(client)

        api.thing()
        assertTrue(offline.isOffline.value)
        online = true
        api.thing()

        assertFalse(offline.isOffline.value)
    }

    @Test
    fun aServerErrorFallsBackToTheStaleEntryButIsNotOffline() = runTest {
        val client = FakeNetworkClient { FakeResponse.Status(503) }
        cache.entries[key] = CachedResponseEntity(key, """{"name":"cached"}""", fetchedAt = clock)
        clock += 30 * day

        val result = api(client).thing()

        assertEquals(Thing("cached"), assertIs<DataResult.Success<Thing>>(result).value)
        assertFalse(offline.isOffline.value)
    }

    @Test
    fun a404IsFinalAndNeverReplacedByCachedData() = runTest {
        val client = FakeNetworkClient { FakeResponse.Status(404) }
        cache.entries[key] = CachedResponseEntity(key, """{"name":"cached"}""", fetchedAt = clock)
        clock += 30 * day

        val result = api(client).thing()

        assertEquals(DataError.NotFound, assertIs<DataResult.Failure<DataError>>(result).error)
        assertFalse(offline.isOffline.value)
    }

    @Test
    fun anUnreadableResponseFailsAndIsNotCached() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"unexpected":true}""") }

        val result = api(client).thing()

        assertEquals(DataError.Unexpected, assertIs<DataResult.Failure<DataError>>(result).error)
        assertEquals(emptyMap(), cache.entries)
    }

    @Test
    fun anUnreadableCacheEntryIsIgnoredAndReplaced() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = CachedResponseEntity(key, "not json", fetchedAt = clock)

        val result = api(client).thing()

        assertEquals(Thing("network"), assertIs<DataResult.Success<Thing>>(result).value)
        assertEquals("""{"name":"network"}""", cache.entries.getValue(key).body)
    }

    @Test
    fun whenCachingIsOffNothingIsReadOrWritten() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok("""{"name":"network"}""") }
        cache.entries[key] = CachedResponseEntity(key, """{"name":"cached"}""", fetchedAt = clock)

        val result = api(client, DndCacheConfig(enabled = false)).thing()

        assertEquals(Thing("network"), assertIs<DataResult.Success<Thing>>(result).value)
        assertEquals(0, cache.reads)
        assertEquals("""{"name":"cached"}""", cache.entries.getValue(key).body)
    }

    @Test
    fun cacheKeysAndOriginsAreStable() {
        assertEquals("/monsters", cacheKey("/monsters", emptyMap()))
        assertEquals("/monsters?a=1&b=2", cacheKey("/monsters", mapOf("b" to "2", "a" to "1")))
        assertEquals("https://www.dnd5eapi.co", originOf("https://www.dnd5eapi.co/api/2014"))
        assertEquals("https://host:8080", originOf("https://host:8080/v1/"))
        assertEquals("https://host", originOf("https://host"))
        assertEquals("1", 1.0.toQueryValue())
        assertEquals("0.25", 0.25.toQueryValue())
    }
}
