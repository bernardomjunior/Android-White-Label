plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.core.ui"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        withHostTest { }
    }

    jvm()

    compilerOptions {
        // Material 3 Expressive and the adaptive list-detail scaffold are experimental. The opt-ins
        // live here, in the one module that wraps them.
        optIn.add("androidx.compose.material3.ExperimentalMaterial3ExpressiveApi")
        optIn.add("androidx.compose.material3.ExperimentalMaterial3Api")
        optIn.add("androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi")
    }

    sourceSets {
        commonMain.dependencies {
            // api: BrandTheme takes a BrandConfig, so callers need the brand types.
            api(project(":core:brand"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.ui)
            implementation(libs.compose.material3)
            implementation(libs.compose.material3.adaptive.navigation.suite)
            implementation(libs.compose.adaptive.layout)
            implementation(libs.compose.adaptive.navigation)
            implementation(libs.navigationevent.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.compose.tooling.preview)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        // UI tests run on the JVM, where they can render without a device.
        jvmTest.dependencies {
            implementation(libs.compose.ui.test)
            implementation(compose.desktop.currentOs)
        }
    }
}

dependencies {
    // Lets Android Studio render the @Preview functions of this module.
    androidRuntimeClasspath(libs.compose.tooling)
}
