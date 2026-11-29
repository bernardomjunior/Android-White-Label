package com.bernardo.whitelabel.core.network

/**
 * Network settings. Implemented by the brand configuration layer so this module
 * never hardcodes URLs, headers or keys.
 */
interface NetworkConfig {
    /** Base URL that relative [NetworkRequest.path] values are resolved against. */
    val baseUrl: String

    /** Headers added to every request. Per-request headers win on conflict. */
    val defaultHeaders: Map<String, String>

    val connectTimeoutMillis: Long

    val requestTimeoutMillis: Long

    val loggingEnabled: Boolean
}
