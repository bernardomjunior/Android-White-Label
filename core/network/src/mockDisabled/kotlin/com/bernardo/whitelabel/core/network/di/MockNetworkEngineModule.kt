package com.bernardo.whitelabel.core.network.di

import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Compiled in every build except `USE_MOCK_NETWORK=true` (see `build.gradle.kts`); the real variant is in
 * `src/mockEnabled`. It has the same public signature, so callers do not change, but it contains no mock code.
 *
 * Asking for the engine fails with a message that says how to turn mocking on.
 */
val mockNetworkEngineModule: Module = module {
    single<HttpClientEngine> {
        error(
            "The mock network is not part of this build. " +
                "Set the USE_MOCK_NETWORK=true environment variable and build again (not allowed for release builds).",
        )
    }
}
