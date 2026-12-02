import com.bernardo.whitelabel.buildlogic.mock.GenerateMockResourcesTask
import com.bernardo.whitelabel.buildlogic.mock.MockResourcesPlugin

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    id("whitelabel.mock-resources")
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.shared"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        // Needed by Compose resources (strings.xml, and the mock files in mock builds).
        androidResources {
            enable = true
        }

        withHostTest { }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:brand"))
            implementation(project(":core:network"))
            implementation(project(":core:ui"))
            implementation(project(":sample:dnd"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.tooling.preview)
            implementation(libs.kotlinx.coroutines.core)
            // api: initKoin exposes Koin types (extraModules), so entry points need them on their classpath.
            api(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

dependencies {
    // Lets Android Studio render the @Preview functions of this module.
    androidRuntimeClasspath(libs.compose.tooling)
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.bernardo.whitelabel.shared.generated.resources"

    // This project owns the mock JSON files (shared/mocks/). They are packaged only when
    // USE_MOCK_NETWORK=true. Otherwise this directory is never registered, so no mock file ships.
    // Registered on the platform source sets, not on commonMain: a custom directory on commonMain
    // replaces the default composeResources folder, which would drop the string accessors.
    if (mockResources.useMockNetwork.get()) {
        listOf("androidMain", "jvmMain").forEach { sourceSet ->
            customDirectory(
                sourceSetName = sourceSet,
                directoryProvider = tasks
                    .named<GenerateMockResourcesTask>(MockResourcesPlugin.TASK_NAME)
                    .flatMap { it.outputDirectory },
            )
        }
    }
}
