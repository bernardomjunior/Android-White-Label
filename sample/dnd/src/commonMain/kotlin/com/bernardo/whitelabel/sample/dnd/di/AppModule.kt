package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.brand.sample.SampleBrand
import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.core.network.NetworkConfig
import org.koin.dsl.module

/** Koin bindings of the app's startup: the brand, the network configuration built from it, and the mock files. */
internal val appModule = module {
    single<BrandConfig> { SampleBrand }
    single<NetworkConfig> { BrandNetworkConfig(get()) }
    // Only used by the mock network engine, which is loaded in mock builds.
    single<MockFileSource> { ResourceMockFileSource() }
}
