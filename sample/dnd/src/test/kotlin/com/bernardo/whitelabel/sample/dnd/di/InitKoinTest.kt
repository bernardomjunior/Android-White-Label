package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.brand.BrandConfig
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
    fun networkBaseUrlComesFromTheBrand() {
        val koin = initKoin().koin

        assertEquals(koin.get<BrandConfig>().apiBaseUrl, koin.get<NetworkConfig>().baseUrl)
    }
}
