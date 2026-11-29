package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class NetworkModuleTest {

    @Test
    fun networkModuleResolvesTheClientFromEngineConfigAndLogger() {
        val supporting = module {
            single<HttpClientEngine> { MockEngine { respondOk() } }
            single<NetworkConfig> {
                object : NetworkConfig {
                    override val baseUrl = "https://api.example.com"
                    override val defaultHeaders = emptyMap<String, String>()
                    override val connectTimeoutMillis = 1_000L
                    override val requestTimeoutMillis = 1_000L
                    override val loggingEnabled = false
                }
            }
            single<AppLogger> {
                object : AppLogger {
                    override fun debug(tag: String, message: String) = Unit
                    override fun info(tag: String, message: String) = Unit
                    override fun warn(tag: String, message: String, throwable: Throwable?) = Unit
                    override fun error(tag: String, message: String, throwable: Throwable?) = Unit
                }
            }
        }

        val koin = koinApplication { modules(networkModule, supporting) }.koin

        assertNotNull(koin.get<NetworkClient>())
    }
}
