plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.bernardo.whitelabel.core.brand"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 30

        withHostTest { }
    }

    jvm()

    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
