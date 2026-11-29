package com.bernardo.whitelabel.core.common.di

import com.bernardo.whitelabel.core.common.coroutines.DefaultDispatcherProvider
import com.bernardo.whitelabel.core.common.coroutines.DispatcherProvider
import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.common.logging.KermitAppLogger
import org.koin.dsl.module

/**
 * Koin bindings for `:core:common`. Replace a binding here (or override it in the app)
 * to swap the dispatcher or logging implementation.
 */
val commonModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single<AppLogger> { KermitAppLogger() }
}
