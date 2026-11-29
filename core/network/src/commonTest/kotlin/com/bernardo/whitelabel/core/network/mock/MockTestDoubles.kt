package com.bernardo.whitelabel.core.network.mock

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.NetworkConfig

/** In-memory [MockFileSource]: path relative to `mocks/` -> content. Counts reads. */
internal class FakeMockFileSource(private val files: Map<String, String>) : MockFileSource {
    var listCalls = 0
        private set
    var readCalls = 0
        private set

    override suspend fun listMockFiles(): List<String> {
        listCalls++
        return files.keys.sorted()
    }

    override suspend fun read(path: String): String {
        readCalls++
        return files[path] ?: throw IllegalArgumentException("Missing file $path")
    }
}

internal class RecordingLogger : AppLogger {
    val warnings = mutableListOf<String>()

    override fun debug(tag: String, message: String) = Unit
    override fun info(tag: String, message: String) = Unit
    override fun warn(tag: String, message: String, throwable: Throwable?) {
        warnings += message
    }
    override fun error(tag: String, message: String, throwable: Throwable?) = Unit
}

internal class TestNetworkConfig(override val baseUrl: String = "https://api.example.com/v1") : NetworkConfig {
    override val defaultHeaders: Map<String, String> = emptyMap()
    override val connectTimeoutMillis: Long = 5_000
    override val requestTimeoutMillis: Long = 10_000
    override val loggingEnabled: Boolean = false
}

/** A minimal valid mock file. */
internal fun mockJson(
    name: String = "mock",
    method: String = "GET",
    url: String = "/users",
    extraRequest: String = "",
    response: String = """{ "statusCode": 200, "body": { "ok": true } }""",
    extra: String = "",
): String = """
    {
      "schemaVersion": 1,
      "name": "$name",
      "request": { "method": "$method", "url": "$url"${if (extraRequest.isBlank()) "" else ", $extraRequest"} },
      "response": $response${if (extra.isBlank()) "" else ", $extra"}
    }
""".trimIndent()
