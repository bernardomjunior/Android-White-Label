package com.bernardo.whitelabel.core.network

import kotlin.reflect.KType
import kotlin.reflect.typeOf

/**
 * Entry point for all HTTP calls. Feature code depends only on this interface,
 * so the HTTP library (or a mock) can be replaced without changing callers.
 *
 * There is one function per HTTP verb. Prefer the reified helpers below, such as
 * `client.get<User>("/users/1")`, which pass `responseType` for you.
 *
 * In every function, `path` is relative to [NetworkConfig.baseUrl] or an absolute URL; see
 * [NetworkRequest] for the other parameters. The response body is decoded as `responseType`.
 *
 * Implementations never throw for network, HTTP or decoding problems: they are returned as
 * [NetworkResult.Failure]. Only [kotlinx.coroutines.CancellationException] propagates.
 */
interface NetworkClient {

    suspend fun <T> get(
        path: String,
        responseType: KType,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> post(
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> put(
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> patch(
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    suspend fun <T> delete(
        path: String,
        responseType: KType,
        body: NetworkBody? = null,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>

    /** A HEAD response has no body, so there is no response type: read the status and headers. */
    suspend fun head(
        path: String,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<Unit>

    suspend fun <T> options(
        path: String,
        responseType: KType,
        queryParams: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap(),
        timeoutMillis: Long? = null,
    ): NetworkResult<T>
}

/** [NetworkClient.get] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.get(
    path: String,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = get(path, typeOf<T>(), queryParams, headers, timeoutMillis)

/** [NetworkClient.post] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.post(
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = post(path, typeOf<T>(), body, queryParams, headers, timeoutMillis)

/** [NetworkClient.put] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.put(
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = put(path, typeOf<T>(), body, queryParams, headers, timeoutMillis)

/** [NetworkClient.patch] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.patch(
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = patch(path, typeOf<T>(), body, queryParams, headers, timeoutMillis)

/** [NetworkClient.delete] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.delete(
    path: String,
    body: NetworkBody? = null,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = delete(path, typeOf<T>(), body, queryParams, headers, timeoutMillis)

/** [NetworkClient.options] decoding the response body as [T]. */
suspend inline fun <reified T> NetworkClient.options(
    path: String,
    queryParams: Map<String, String> = emptyMap(),
    headers: Map<String, String> = emptyMap(),
    timeoutMillis: Long? = null,
): NetworkResult<T> = options(path, typeOf<T>(), queryParams, headers, timeoutMillis)
