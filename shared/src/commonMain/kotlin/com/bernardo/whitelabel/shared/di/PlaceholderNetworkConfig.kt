package com.bernardo.whitelabel.shared.di

import com.bernardo.whitelabel.core.network.NetworkConfig

/**
 * Temporary [NetworkConfig] until the brand configuration layer exists.
 *
 * The URL is a reserved example domain, not a real backend. The brand layer will replace
 * this class by binding its own [NetworkConfig] in [initKoin].
 */
internal class PlaceholderNetworkConfig : NetworkConfig {
    override val baseUrl: String = "https://api.example.com"
    override val defaultHeaders: Map<String, String> = emptyMap()
    override val connectTimeoutMillis: Long = 10_000
    override val requestTimeoutMillis: Long = 30_000
    override val loggingEnabled: Boolean = true
}
