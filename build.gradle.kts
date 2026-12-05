import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}

// Source folders of the multiplatform modules drop the "Main" suffix. Only the folders change:
// source sets keep their Gradle names.
//   commonMain -> src/main, commonTest -> src/test
//   androidMain -> src/android, jvmMain -> src/jvm (and so on for new targets)
//   other source sets (jvmTest, ...) keep a folder with their own name
// Compose resources do not follow this by themselves: a module that has them registers
// src/main/composeResources in its build file.
subprojects {
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.configureEach {
                val folder = when (name) {
                    "commonMain" -> "main"
                    "commonTest" -> "test"
                    else -> name.removeSuffix("Main")
                }
                kotlin.setSrcDirs(listOf("src/$folder/kotlin"))
                resources.setSrcDirs(listOf("src/$folder/resources"))
            }
        }
    }
}
