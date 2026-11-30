package com.bernardo.whitelabel

import android.app.Application
import com.bernardo.whitelabel.shared.di.initKoin

/**
 * Android application class. Starts the shared Koin setup; `USE_MOCK_NETWORK` is a build-time
 * value (constant `false` in release builds).
 */
class WhiteLabelApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(useMockNetwork = BuildConfig.USE_MOCK_NETWORK)
    }
}
