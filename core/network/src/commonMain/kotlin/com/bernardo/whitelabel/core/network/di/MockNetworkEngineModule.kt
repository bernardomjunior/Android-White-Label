package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.mock.MockEngineFactory
import com.bernardo.whitelabel.core.network.mock.MockFileSource
import com.bernardo.whitelabel.core.network.mock.MockParser
import com.bernardo.whitelabel.core.network.mock.MockRepository
import com.bernardo.whitelabel.core.network.mock.ResourceMockFileSource
import com.bernardo.whitelabel.core.network.mock.ScenarioStateStore
import io.ktor.client.engine.HttpClientEngine
import org.koin.core.module.Module
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.withOptions
import org.koin.dsl.module

/**
 * Engine module that answers every call from the JSON files in `core/network/mocks/`.
 * Load it together with [networkModule] when mocking is on. Its counterpart is [liveNetworkEngineModule].
 *
 * The files are packaged only in builds made with `USE_MOCK_NETWORK=true`.
 * It needs a `NetworkConfig` (for the base path) and an `AppLogger`.
 */
val mockNetworkEngineModule: Module = module {
    single<MockFileSource> { ResourceMockFileSource() }
    single { MockRepository(source = get(), parser = MockParser(), logger = get()) }
    single { ScenarioStateStore() }
    single<HttpClientEngine> {
        MockEngineFactory(
            repository = get(),
            scenarios = get(),
            logger = get(),
            baseUrl = get<NetworkConfig>().baseUrl,
        ).create()
    } withOptions {
        onClose { it?.close() }
    }
}
