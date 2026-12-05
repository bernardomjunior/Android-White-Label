package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.RequestInterceptor
import com.bernardo.whitelabel.core.network.internal.KtorNetworkClient
import com.bernardo.whitelabel.core.network.internal.createHttpClient
import kotlinx.serialization.json.Json
import org.koin.dsl.module

/**
 * Binds [NetworkClient].
 *
 * It needs these bindings from elsewhere:
 * - `io.ktor.client.engine.HttpClientEngine`: the live or mock engine module of this module.
 * - [com.bernardo.whitelabel.core.network.NetworkConfig]: provided by the app / brand layer.
 * - [com.bernardo.whitelabel.core.common.logging.AppLogger]: provided by `commonModule`.
 *
 * Every [RequestInterceptor] bound in Koin is applied, in registration order.
 */
val networkModule = module {
    single<NetworkClient> {
        KtorNetworkClient(
            client = createHttpClient(engine = get(), config = get(), logger = get()),
            config = get(),
            interceptors = getAll<RequestInterceptor>(),
            json = Json {
                ignoreUnknownKeys = true
                explicitNulls = false
            },
        )
    }
}
