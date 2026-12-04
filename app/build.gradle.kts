plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("whitelabel.mock-guard")
}

android {
    namespace = "com.bernardo.whitelabel"
    compileSdk {
        // Compose 1.13 requires API 37.1 or later.
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.bernardo.whitelabel"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            // From the USE_MOCK_NETWORK environment variable (default false).
            buildConfigField("boolean", "USE_MOCK_NETWORK", mockGuard.useMockNetwork.get().toString())
        }
        release {
            // Always a constant false, so R8 can drop the mock branch.
            buildConfigField("boolean", "USE_MOCK_NETWORK", "false")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":sample:dnd"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.runtime)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.koin.android)
    // Lets Android Studio render the @Preview functions of :sample:dnd.
    debugImplementation(libs.compose.tooling)
}

// Release guard: any release build fails when USE_MOCK_NETWORK=true.
tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    dependsOn("guardMockRelease")
}

// Release outputs must not contain mock files. Runs after the APK / AAB is packaged.
mockGuard.archives.from(
    layout.buildDirectory.asFileTree.matching {
        include("outputs/apk/release/*.apk", "outputs/bundle/release/*.aab")
    },
)
val releaseOutputTasks = tasks.matching { it.name == "assembleRelease" || it.name == "bundleRelease" }
releaseOutputTasks.configureEach {
    finalizedBy("verifyNoMockFiles")
}
tasks.named("verifyNoMockFiles") {
    mustRunAfter(releaseOutputTasks)
}
