package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.execute
import com.bernardo.whitelabel.sample.dnd.DndCacheConfig
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

/**
 * Access to the D&D 5e API, shared by every feature, with a response cache. Paths are relative to
 * the brand's API base URL (which already contains the ruleset path, for example `/api/2014`).
 *
 * How a GET is answered:
 * 1. A cached response younger than the time to live is used without touching the network.
 * 2. Otherwise the API is asked. A success is cached and returned.
 * 3. If the API cannot be reached (or answers with a server error) and an older cached response
 *    exists, that one is returned. A 404 is final: it is never replaced by cached data.
 *
 * Every outcome is reported to [offline], so the UI can show one "offline" banner.
 *
 * @property origin scheme and host of the API (`https://host`), for resources the API serves
 * outside its versioned path, such as images.
 */
internal class SrdApi(
    private val client: NetworkClient,
    private val cache: CachedResponseDao,
    private val offline: OfflineTracker,
    val origin: String,
    private val config: DndCacheConfig,
    private val now: () -> Long,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun <T> get(
        path: String,
        query: Map<String, String>,
        serializer: KSerializer<T>,
    ): DataResult<T, DataError> {
        val key = cacheKey(path, query)
        val cached = if (config.enabled) cache.get(key) else null

        if (cached != null && now() - cached.fetchedAt < config.timeToLive.inWholeMilliseconds) {
            decode(cached.body, serializer)?.let { return DataResult.Success(it) }
        }

        return when (val result = client.execute<String>(NetworkRequest(HttpMethod.GET, path, queryParams = query))) {
            is NetworkResult.Success -> {
                offline.report(false)
                val value = decode(result.data, serializer) ?: return DataResult.Failure(DataError.Unexpected)
                if (config.enabled) cache.put(CachedResponseEntity(key, result.data, now()))
                DataResult.Success(value)
            }
            is NetworkResult.Failure -> {
                val error = result.toDataError()
                // Only a missing connection means "offline"; any answer from the server means we reached it.
                offline.report(error == DataError.Network)
                val fallback = cached?.takeIf { error != DataError.NotFound }?.let { decode(it.body, serializer) }
                if (fallback != null) DataResult.Success(fallback) else DataResult.Failure(error)
            }
        }
    }

    /** Null when [body] is not valid for [serializer]. */
    private fun <T> decode(body: String, serializer: KSerializer<T>): T? =
        try {
            json.decodeFromString(serializer, body)
        } catch (_: IllegalArgumentException) {
            // kotlinx.serialization's SerializationException is an IllegalArgumentException.
            null
        }
}

/** [SrdApi.get] with the serializer taken from the type. */
internal suspend inline fun <reified T> SrdApi.get(
    path: String,
    query: Map<String, String> = emptyMap(),
): DataResult<T, DataError> = get(path, query, serializer<T>())

/** Stable cache key for a request: the path and its query parameters in alphabetical order. */
internal fun cacheKey(path: String, query: Map<String, String>): String =
    if (query.isEmpty()) {
        path
    } else {
        path + "?" + query.toSortedMap().entries.joinToString("&") { (name, value) -> "$name=$value" }
    }

/** Scheme and host (and port) of [url]: `https://host/api/2014` becomes `https://host`. */
internal fun originOf(url: String): String {
    val schemeEnd = url.indexOf("://")
    if (schemeEnd < 0) return url.trimEnd('/')
    val pathStart = url.indexOf('/', schemeEnd + 3)
    return if (pathStart < 0) url else url.substring(0, pathStart)
}

/** Number as the API expects it in a query: `1.0` becomes `1`, `0.25` stays `0.25`. */
internal fun Double.toQueryValue(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
