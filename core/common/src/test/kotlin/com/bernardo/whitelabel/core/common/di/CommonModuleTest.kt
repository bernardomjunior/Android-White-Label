package com.bernardo.whitelabel.core.common.di

import com.bernardo.whitelabel.core.common.coroutines.DispatcherProvider
import com.bernardo.whitelabel.core.common.logging.AppLogger
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertNotNull

class CommonModuleTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun commonModuleResolvesItsBindings() {
        val koin = startKoin { modules(commonModule) }.koin

        assertNotNull(koin.get<DispatcherProvider>())
        assertNotNull(koin.get<AppLogger>())
    }
}
