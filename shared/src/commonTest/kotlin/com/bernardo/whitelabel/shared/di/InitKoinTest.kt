package com.bernardo.whitelabel.shared.di

import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class InitKoinTest {

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun resolvesNetworkClientWithLiveNetworkByDefault() {
        val koin = initKoin().koin

        assertNotNull(koin.get<NetworkClient>())
    }

    @Test
    fun resolvesNetworkClientWithMockNetwork() {
        val koin = initKoin(useMockNetwork = true).koin

        assertNotNull(koin.get<NetworkClient>())
    }

    @Test
    fun bindsThePlaceholderNetworkConfig() {
        val koin = initKoin().koin

        assertEquals("https://api.example.com", koin.get<NetworkConfig>().baseUrl)
    }
}
