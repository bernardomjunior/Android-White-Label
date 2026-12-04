plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.core.font"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        // Needed by Compose resources (the font files).
        androidResources {
            enable = true
        }
    }

    jvm()

    sourceSets {
        commonMain.dependencies {
            // api: the fonts are exposed as BrandFonts, a type of :core:ui.
            api(project(":core:ui"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
        }
    }
}

compose.resources {
    publicResClass = false
    packageOfResClass = "com.bernardo.whitelabel.core.font.generated.resources"
}
