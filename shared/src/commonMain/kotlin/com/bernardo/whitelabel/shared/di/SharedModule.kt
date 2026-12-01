package com.bernardo.whitelabel.shared.di

import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.shared.brand.SampleBrand
import org.koin.dsl.module

/** Koin bindings owned by `:shared`: the brand, the network configuration built from it, and the mock files. */
internal val sharedModule = module {
    single<BrandConfig> { SampleBrand }
    single<NetworkConfig> { BrandNetworkConfig(get()) }
    // Only used by the mock network engine, which is loaded in mock builds.
    single<MockFileSource> { ResourceMockFileSource() }
}
