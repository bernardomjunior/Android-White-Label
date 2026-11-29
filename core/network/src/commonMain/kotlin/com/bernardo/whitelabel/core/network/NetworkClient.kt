package com.bernardo.whitelabel.core.network

import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * Entry point for all HTTP calls. Feature code depends only on this interface,
 * so the HTTP library (or a mock) can be replaced without changing callers.
 */
interface NetworkClient {

    /**
     * Executes [request] and decodes the response body as [responseType].
     *
     * Never throws for network, HTTP or decoding problems: they are returned as
     * [NetworkResult.Failure]. Only [kotlinx.coroutines.CancellationException] propagates.
     */
    suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T>
}

/** Executes [request] and decodes the response body as [T]. */
suspend inline fun <reified T> NetworkClient.execute(request: NetworkRequest): NetworkResult<T> =
    execute(request, typeOf<T>())
