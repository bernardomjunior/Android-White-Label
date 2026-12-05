package com.bernardo.whitelabel.core.network.di

import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Binds the platform's `io.ktor.client.engine.HttpClientEngine` for real network calls.
 * Each target provides its own engine (OkHttp on Android and JVM).
 */
internal expect val platformEngineModule: Module

/**
 * Engine module for real network calls. Load it together with [networkModule]
 * when mocking is off. Its counterpart for mocks is `mockNetworkEngineModule`.
 */
val liveNetworkEngineModule: Module = module {
    includes(platformEngineModule)
}
