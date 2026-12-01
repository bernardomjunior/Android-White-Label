package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.execute

/**
 * Access to the D&D 5e API, shared by every feature. Paths are relative to the brand's API base
 * URL (which already contains the ruleset path, for example `/api/2014`). Each feature declares
 * its own endpoints on top of [get] in its `data` folder.
 */
internal class SrdApi(val client: NetworkClient) {

    suspend inline fun <reified T> get(path: String, query: Map<String, String> = emptyMap()): NetworkResult<T> =
        client.execute(NetworkRequest(HttpMethod.GET, path, queryParams = query))
}

/** Number as the API expects it in a query: `1.0` becomes `1`, `0.25` stays `0.25`. */
internal fun Double.toQueryValue(): String =
    if (this % 1.0 == 0.0) toLong().toString() else toString()
