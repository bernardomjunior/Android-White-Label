package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

private const val HTTP_NOT_FOUND = 404

/** Maps a network result to a [DataResult], converting the body with [transform] on success. */
internal inline fun <T, R> NetworkResult<T>.toDataResult(transform: (T) -> R): DataResult<R, DataError> =
    when (this) {
        is NetworkResult.Success -> DataResult.Success(transform(data))
        is NetworkResult.Failure -> DataResult.Failure(toDataError())
    }

internal fun NetworkResult.Failure.toDataError(): DataError = when (this) {
    is NetworkResult.Failure.Http ->
        if (statusCode == HTTP_NOT_FOUND) DataError.NotFound else DataError.Unexpected
    is NetworkResult.Failure.Timeout, is NetworkResult.Failure.Generic -> DataError.Network
    is NetworkResult.Failure.Serialization -> DataError.Unexpected
}
