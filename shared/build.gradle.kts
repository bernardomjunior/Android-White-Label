plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.shared"
        compileSdk = 37
        minSdk = 30

        // Needed by Compose resources (strings.xml).
        androidResources {
            enable = true
        }

        withHostTest { }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:network"))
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
}
