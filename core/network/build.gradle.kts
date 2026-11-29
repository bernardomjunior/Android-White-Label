import com.bernardo.whitelabel.buildlogic.mock.GenerateMockResourcesTask
import com.bernardo.whitelabel.buildlogic.mock.MockResourcesPlugin

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    id("whitelabel.mock-resources")
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.core.network"
        compileSdk = 37
        minSdk = 30

        // Needed by Compose resources (the mock files, only when USE_MOCK_NETWORK=true).
        androidResources {
            enable = true
        }

        withHostTest { }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.mock)
            api(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
            implementation(libs.kermit)
            implementation(libs.compose.runtime)
            implementation(libs.compose.components.resources)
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
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.bernardo.whitelabel.core.network.mock.resources"
    // The Res class must exist even when no mock files are packaged, so the mock code always compiles.
    generateResClass = always

    // Mock files are packaged only when USE_MOCK_NETWORK=true. Otherwise this directory is never registered.
    if (mockResources.useMockNetwork.get()) {
        customDirectory(
            sourceSetName = "commonMain",
            directoryProvider = tasks
                .named<GenerateMockResourcesTask>(MockResourcesPlugin.TASK_NAME)
                .flatMap { it.outputDirectory },
        )
    }
}
