package com.bernardo.whitelabel.shared.di

import com.bernardo.whitelabel.shared.health.HealthViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings owned by `:shared` (screens and their ViewModels). */
internal val sharedModule = module {
    viewModelOf(::HealthViewModel)
}
