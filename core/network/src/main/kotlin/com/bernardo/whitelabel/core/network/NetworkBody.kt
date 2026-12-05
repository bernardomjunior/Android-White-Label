package com.bernardo.whitelabel.core.network

import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

/** Body of a [NetworkRequest]. */
sealed interface NetworkBody {

    /** No body. */
    data object Empty : NetworkBody

    /** Plain text body, sent with the given [contentType]. */
    data class Text(
        val content: String,
        val contentType: String = "text/plain",
    ) : NetworkBody

    /** A value serialized as JSON with [serializer]. */
    data class Json<T>(
        val value: T,
        val serializer: KSerializer<T>,
    ) : NetworkBody
}

/** Creates a [NetworkBody.Json] using the serializer of [T]. */
inline fun <reified T> jsonBody(value: T): NetworkBody = NetworkBody.Json(value, serializer<T>())
