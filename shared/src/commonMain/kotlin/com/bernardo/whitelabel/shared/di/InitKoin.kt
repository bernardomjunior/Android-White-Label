package com.bernardo.whitelabel.shared.di

import com.bernardo.whitelabel.core.common.di.commonModule
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.di.liveNetworkEngineModule
import com.bernardo.whitelabel.core.network.di.mockNetworkEngineModule
import com.bernardo.whitelabel.core.network.di.networkModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.module

/**
 * Shared Koin startup, called once by every platform entry point.
 *
 * @param useMockNetwork build-time value of `USE_MOCK_NETWORK`: `true` answers network calls
 * from the mock files, `false` (default) uses the real network.
 * @param extraModules bindings supplied by the platform entry point.
 */
fun initKoin(
    useMockNetwork: Boolean = false,
    extraModules: List<org.koin.core.module.Module> = emptyList(),
): KoinApplication = startKoin {
    modules(
        commonModule,
        module { single<NetworkConfig> { PlaceholderNetworkConfig() } },
        networkModule,
        if (useMockNetwork) mockNetworkEngineModule else liveNetworkEngineModule,
        sharedModule,
    )
    modules(extraModules)
}
