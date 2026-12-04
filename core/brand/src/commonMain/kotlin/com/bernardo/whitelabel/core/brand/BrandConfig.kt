package com.bernardo.whitelabel.core.brand

/**
 * Everything that makes one brand different from another. Pure Kotlin on purpose: no Compose, no
 * Android types, so it can be read from any module (including the ones that build the network
 * configuration).
 *
 * Feature code never names a brand. It reads these values through the app theme and the Koin
 * bindings built from this interface. A fork supplies its own implementation (see `SampleBrand`
 * in the `sample` package). Secrets and per-brand keys do not belong here: read them from `local.properties`
 * or environment variables at build time.
 */
interface BrandConfig {
    /** Display name of the app, for places that cannot use a localized string (window title). */
    val appName: String

    /** Base URL of the brand's API, including any version path (`https://host/api/v1`). */
    val apiBaseUrl: String

    /** Colors for light and dark mode. */
    val colors: BrandColors

    /** Which parts of the app this brand ships. Everything is on unless a brand turns it off. */
    val features: BrandFeatures get() = BrandFeatures()
}
