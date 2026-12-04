import com.bernardo.whitelabel.buildlogic.guard.GenerateBuildFlagsTask
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    id("whitelabel.mock-guard")
}

// BuildFlags.kt: the USE_MOCK_NETWORK value fixed at build time (Desktop has no BuildConfig).
val generateBuildFlags = tasks.register<GenerateBuildFlagsTask>("generateBuildFlags") {
    group = "mocks"
    description = "Generates BuildFlags.kt from the USE_MOCK_NETWORK environment variable."
    packageName.set("com.bernardo.whitelabel.desktop")
    useMockNetwork.set(mockGuard.useMockNetwork)
    outputDirectory.set(layout.buildDirectory.dir("generated/buildFlags/kotlin"))
}

kotlin {
    jvm()

    sourceSets {
        jvmMain {
            kotlin.srcDir(generateBuildFlags.flatMap { it.outputDirectory })
            dependencies {
                implementation(project(":sample:dnd"))
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.bernardo.whitelabel.desktop.MainKt"

        nativeDistributions {
            // Linux: Deb, Rpm. Windows: Msi, Exe (Windows installers can only be built on Windows).
            targetFormats(TargetFormat.Deb, TargetFormat.Rpm, TargetFormat.Msi, TargetFormat.Exe)
            packageName = "white-label"
            packageVersion = "1.0.0"
        }
    }
}

// Distribution tasks (package*, create*Distributable, ...) fail when USE_MOCK_NETWORK=true and
// must not ship mock files. The distribution is built from the runtime jars, so those are inspected.
mockGuard.archives.from(
    configurations.named("jvmRuntimeClasspath").map { classpath -> classpath.filter { it.name.endsWith(".jar") } },
)
val distributionTaskName = Regex("(?i)^(package|create|run)\\w*(Distributable|Distribution|Deb|Rpm|Msi|Exe|Dmg|UberJar)\\w*$")
tasks.matching { distributionTaskName.matches(it.name) }.configureEach {
    dependsOn("guardMockRelease", "verifyNoMockFiles")
}
