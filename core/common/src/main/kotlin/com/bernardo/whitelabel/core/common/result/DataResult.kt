package com.bernardo.whitelabel.core.common.result

/**
 * Result of an operation that can fail with a typed error [E].
 *
 * Used across layers so failures are values, not exceptions.
 */
sealed interface DataResult<out T, out E> {
    data class Success<out T>(val value: T) : DataResult<T, Nothing>
    data class Failure<out E>(val error: E) : DataResult<Nothing, E>
}

val DataResult<*, *>.isSuccess: Boolean get() = this is DataResult.Success

val DataResult<*, *>.isFailure: Boolean get() = this is DataResult.Failure

fun <T, E> DataResult<T, E>.getOrNull(): T? = when (this) {
    is DataResult.Success -> value
    is DataResult.Failure -> null
}

fun <T, E> DataResult<T, E>.errorOrNull(): E? = when (this) {
    is DataResult.Success -> null
    is DataResult.Failure -> error
}

inline fun <T, E> DataResult<T, E>.getOrElse(onFailure: (E) -> T): T = when (this) {
    is DataResult.Success -> value
    is DataResult.Failure -> onFailure(error)
}

inline fun <T, E, R> DataResult<T, E>.map(transform: (T) -> R): DataResult<R, E> = when (this) {
    is DataResult.Success -> DataResult.Success(transform(value))
    is DataResult.Failure -> this
}

inline fun <T, E, F> DataResult<T, E>.mapError(transform: (E) -> F): DataResult<T, F> = when (this) {
    is DataResult.Success -> this
    is DataResult.Failure -> DataResult.Failure(transform(error))
}

inline fun <T, E, R> DataResult<T, E>.flatMap(transform: (T) -> DataResult<R, E>): DataResult<R, E> =
    when (this) {
        is DataResult.Success -> transform(value)
        is DataResult.Failure -> this
    }

inline fun <T, E, R> DataResult<T, E>.fold(onSuccess: (T) -> R, onFailure: (E) -> R): R = when (this) {
    is DataResult.Success -> onSuccess(value)
    is DataResult.Failure -> onFailure(error)
}

inline fun <T, E> DataResult<T, E>.onSuccess(action: (T) -> Unit): DataResult<T, E> {
    if (this is DataResult.Success) action(value)
    return this
}

inline fun <T, E> DataResult<T, E>.onFailure(action: (E) -> Unit): DataResult<T, E> {
    if (this is DataResult.Failure) action(error)
    return this
}
