package com.bernardo.whitelabel.core.network.internal

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.NetworkConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.HttpHeaders

private const val LOG_TAG = "Network"

/**
 * Builds the Ktor [HttpClient] used by [KtorNetworkClient].
 *
 * The [engine] decides how calls are answered (real network or mock), everything else
 * is identical for both.
 */
internal fun createHttpClient(
    engine: HttpClientEngine,
    config: NetworkConfig,
    logger: AppLogger,
): HttpClient = HttpClient(engine) {
    // HTTP errors are mapped to NetworkResult.Failure.Http by KtorNetworkClient.
    expectSuccess = false

    install(HttpTimeout) {
        connectTimeoutMillis = config.connectTimeoutMillis
        requestTimeoutMillis = config.requestTimeoutMillis
    }

    install(Logging) {
        this.logger = AppLoggerAdapter(logger)
        level = if (config.loggingEnabled) LogLevel.ALL else LogLevel.NONE
        sanitizeHeader { header -> header.equals(HttpHeaders.Authorization, ignoreCase = true) }
    }
}

private class AppLoggerAdapter(private val logger: AppLogger) : Logger {
    override fun log(message: String) {
        logger.debug(LOG_TAG, message)
    }
}
