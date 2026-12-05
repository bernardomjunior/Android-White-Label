package com.bernardo.whitelabel.core.network.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.module.Module
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.withOptions
import org.koin.dsl.module

internal actual val platformEngineModule: Module = module {
    single<HttpClientEngine> { OkHttp.create() } withOptions {
        onClose { it?.close() }
    }
}
