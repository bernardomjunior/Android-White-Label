package com.bernardo.whitelabel.core.network.di

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.execute
import com.bernardo.whitelabel.core.network.mock.FakeMockFileSource
import com.bernardo.whitelabel.core.network.mock.MockFileSource
import com.bernardo.whitelabel.core.network.mock.RecordingLogger
import com.bernardo.whitelabel.core.network.mock.TestNetworkConfig
import com.bernardo.whitelabel.core.network.mock.mockJson
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.test.runTest
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class MockNetworkEngineModuleTest {

    private val supporting = module {
        single<NetworkConfig> { TestNetworkConfig() }
        single<AppLogger> { RecordingLogger() }
    }

    @Test
    fun mockModuleBindsAMockEngine() {
        val app = koinApplication { modules(mockNetworkEngineModule, supporting) }
        try {
            assertIs<MockEngine>(app.koin.get<HttpClientEngine>())
        } finally {
            app.close()
        }
    }

    @Test
    fun networkClientAnswersFromMockFiles() = runTest {
        val files = module {
            single<MockFileSource> {
                FakeMockFileSource(mapOf("health/get.json" to mockJson(url = "/health", response = """{ "statusCode": 200, "body": "OK" }""")))
            }
        }
        val app = koinApplication { modules(networkModule, mockNetworkEngineModule, supporting, files) }
        try {
            val result = app.koin.get<NetworkClient>().execute<String>(NetworkRequest(HttpMethod.GET, "health"))

            assertEquals("OK", assertIs<NetworkResult.Success<String>>(result).data)
        } finally {
            app.close()
        }
    }
}
