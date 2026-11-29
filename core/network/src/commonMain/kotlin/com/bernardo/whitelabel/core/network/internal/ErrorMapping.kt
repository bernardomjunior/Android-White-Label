package com.bernardo.whitelabel.core.network.internal

import com.bernardo.whitelabel.core.network.NetworkResult
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.serialization.SerializationException

/**
 * Maps an exception thrown while executing a call to a [NetworkResult.Failure].
 *
 * Coroutine cancellation must be rethrown by the caller before reaching this function.
 */
internal fun Throwable.toFailure(): NetworkResult.Failure = when (this) {
    is HttpRequestTimeoutException,
    is ConnectTimeoutException,
    is SocketTimeoutException,
    -> NetworkResult.Failure.Timeout(this)

    is SerializationException -> NetworkResult.Failure.Serialization(this)

    else -> NetworkResult.Failure.Generic(this)
}
