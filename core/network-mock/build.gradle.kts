plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
}

// Mock engine for :core:network. It is a dependency of :core:network only when USE_MOCK_NETWORK=true,
// so default and release builds contain none of this code. It must never depend on :core:network.
kotlin {
    android {
        namespace = "com.bernardo.whitelabel.core.networkmock"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        withHostTest { }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            // Public API types: AppLogger and the Ktor HttpClientEngine returned by createMockEngine.
            api(project(":core:common"))
            api(libs.ktor.client.core)
            api(libs.ktor.client.mock)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
