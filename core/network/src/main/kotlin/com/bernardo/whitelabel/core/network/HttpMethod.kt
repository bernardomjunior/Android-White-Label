package com.bernardo.whitelabel.core.network

/** HTTP verbs supported by [NetworkRequest]. Independent from any HTTP library. */
enum class HttpMethod {
    GET,
    POST,
    PUT,
    PATCH,
    DELETE,
    HEAD,
    OPTIONS,
}
