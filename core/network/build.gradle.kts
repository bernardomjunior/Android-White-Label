plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
}

// Mock support is compiled in only when the USE_MOCK_NETWORK environment variable is `true`
// (read at build time, default false). In every other build, including release, :core:network-mock
// is not even a dependency, so no mock code ships.
val useMockNetwork: Boolean = providers.environmentVariable("USE_MOCK_NETWORK")
    .map { it.trim().equals("true", ignoreCase = true) }
    .orElse(false)
    .get()

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.core.network"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        withHostTest { }
    }

    jvm()

    sourceSets {
        commonMain {
            // Both folders declare the same public `mockNetworkEngineModule`: the real one binds the mock
            // engine, the stub fails with a clear message. Exactly one of them is compiled.
            kotlin.srcDir(if (useMockNetwork) "src/mockEnabled/kotlin" else "src/mockDisabled/kotlin")

            dependencies {
                implementation(project(":core:common"))
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.logging)
                api(libs.kotlinx.serialization.json)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.koin.core)
                implementation(libs.kermit)
                if (useMockNetwork) {
                    implementation(project(":core:network-mock"))
                }
            }
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
            implementation(libs.koin.test)
            implementation(libs.ktor.client.mock)
        }
    }
}
