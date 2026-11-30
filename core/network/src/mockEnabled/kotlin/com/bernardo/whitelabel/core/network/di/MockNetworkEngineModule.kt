package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.networkmock.createMockEngine
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.Module
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.withOptions
import org.koin.dsl.module

/**
 * Compiled only when `USE_MOCK_NETWORK=true` (see `build.gradle.kts`); the other variant is in `src/mockDisabled`.
 *
 * Engine module that answers every call from the project's JSON mock files. Load it together with
 * [networkModule]; its counterpart is [liveNetworkEngineModule].
 *
 * It needs a [MockFileSource] (provided by the project), a `NetworkConfig` (for the base path)
 * and an `AppLogger`.
 */
val mockNetworkEngineModule: Module = module {
    single<HttpClientEngine> {
        val files = get<MockFileSource>()
        createMockEngine(
            listFiles = files::listMockFiles,
            readFile = files::read,
            logger = get(),
            baseUrl = get<NetworkConfig>().baseUrl,
        )
    } withOptions {
        onClose { it?.close() }
    }
}
