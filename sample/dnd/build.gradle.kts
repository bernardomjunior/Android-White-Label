import com.bernardo.whitelabel.buildlogic.mock.GenerateMockResourcesTask
import com.bernardo.whitelabel.buildlogic.mock.MockResourcesPlugin

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    id("whitelabel.mock-resources")
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.sample.dnd"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        // Needed by Compose resources (strings, drawables and fonts, and the mock files in mock builds).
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
            // Local storage: Room (favorites) with the bundled SQLite driver, DataStore (settings).
            implementation(libs.room.runtime)
            implementation(libs.sqlite.bundled)
            implementation(libs.datastore.preferences.core)
            // Images: Coil 3 loads over the Ktor client.
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)
        }
        androidMain.dependencies {
            // androidContext() gives the platform storage code the application context.
            implementation(libs.koin.android)
            // The Ktor engine Coil uses (same engine as :core:network).
            implementation(libs.ktor.client.okhttp)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }
    }
}

dependencies {
    // Lets Android Studio render the @Preview functions of this module.
    androidRuntimeClasspath(libs.compose.tooling)

    // Room's compiler runs once per target that holds Room annotations (the database is in commonMain).
    add("kspAndroid", libs.room.compiler)
    add("kspJvm", libs.room.compiler)
}

room {
    // Exported schemas are checked in, so migrations can be tested against them later.
    schemaDirectory("$projectDir/schemas")
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.bernardo.whitelabel.sample.dnd.generated.resources"

    // Strings, drawables and fonts live in src/main/, like the shared code (see the root build file).
    customDirectory(
        sourceSetName = "commonMain",
        directoryProvider = provider { layout.projectDirectory.dir("src/main/composeResources") },
    )

    // This project owns the mock JSON files (sample/dnd/mocks/). They are packaged only when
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
