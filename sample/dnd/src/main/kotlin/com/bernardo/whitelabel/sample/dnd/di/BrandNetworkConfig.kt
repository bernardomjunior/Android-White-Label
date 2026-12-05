package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.NetworkConfig

/** [NetworkConfig] built from the brand: the base URL comes from [BrandConfig.apiBaseUrl]. */
internal class BrandNetworkConfig(brand: BrandConfig) : NetworkConfig {
    override val baseUrl: String = brand.apiBaseUrl
    override val defaultHeaders: Map<String, String> = emptyMap()
    override val connectTimeoutMillis: Long = 10_000
    override val requestTimeoutMillis: Long = 30_000
    override val loggingEnabled: Boolean = true
}
