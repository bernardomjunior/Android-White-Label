package com.bernardo.whitelabel.shared.di

import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.shared.health.HealthViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings owned by `:shared` (screens and their ViewModels, and the project's mock files). */
internal val sharedModule = module {
    // Only used by the mock network engine, which is loaded in mock builds.
    single<MockFileSource> { ResourceMockFileSource() }
    viewModelOf(::HealthViewModel)
}
