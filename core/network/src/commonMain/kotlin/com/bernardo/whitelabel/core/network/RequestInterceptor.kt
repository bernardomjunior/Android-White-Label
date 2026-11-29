package com.bernardo.whitelabel.core.network

/**
 * Hook that can change a [NetworkRequest] before it is sent, for example to add an
 * auth token or a locale header. Interceptors run in the order they are registered.
 */
fun interface RequestInterceptor {
    suspend fun intercept(request: NetworkRequest): NetworkRequest
}
