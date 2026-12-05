package com.bernardo.whitelabel.core.network

/**
 * Description of an HTTP call, independent from the HTTP library that executes it.
 *
 * @property method HTTP verb.
 * @property path Path relative to [NetworkConfig.baseUrl], or an absolute URL.
 * @property headers Headers for this call, added to [NetworkConfig.defaultHeaders].
 * @property queryParams Query parameters appended to the URL.
 * @property body Request body, or null for none.
 * @property timeoutMillis Overrides [NetworkConfig.requestTimeoutMillis] for this call when set.
 */
data class NetworkRequest(
    val method: HttpMethod,
    val path: String,
    val headers: Map<String, String> = emptyMap(),
    val queryParams: Map<String, String> = emptyMap(),
    val body: NetworkBody? = null,
    val timeoutMillis: Long? = null,
)
