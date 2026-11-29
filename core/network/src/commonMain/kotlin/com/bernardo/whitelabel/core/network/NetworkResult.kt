package com.bernardo.whitelabel.core.network

/**
 * Outcome of a network call. Failures are values, never thrown to callers
 * (except coroutine cancellation).
 */
sealed interface NetworkResult<out T> {

    /** The call succeeded with a 2xx response and the body was decoded as [T]. */
    data class Success<out T>(
        val data: T,
        val statusCode: Int,
        val headers: Map<String, List<String>>,
    ) : NetworkResult<T>

    sealed interface Failure : NetworkResult<Nothing> {

        /** The server answered with a non-2xx status code. */
        data class Http(
            val statusCode: Int,
            val body: String?,
            val headers: Map<String, List<String>>,
        ) : Failure

        /** The call could not reach a response: no connectivity, DNS, TLS, or no mock found. */
        data class Network(val cause: Throwable) : Failure

        /** The call exceeded its time limit. */
        data class Timeout(val cause: Throwable) : Failure

        /** The response body could not be decoded, or the request body could not be encoded. */
        data class Serialization(val cause: Throwable) : Failure
    }
}
