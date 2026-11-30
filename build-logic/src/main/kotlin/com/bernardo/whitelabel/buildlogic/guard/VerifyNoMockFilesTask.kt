package com.bernardo.whitelabel.buildlogic.guard

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/** Fails when any packaged output contains mock files. See [MockFileVerifier]. */
abstract class VerifyNoMockFilesTask : DefaultTask() {

    /** APK, AAB or jar files to inspect. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val archives: ConfigurableFileCollection

    @TaskAction
    fun verify() {
        val files = archives.files.sortedBy { it.path }
        if (files.isEmpty()) {
            throw GradleException("verifyNoMockFiles found nothing to inspect: build the release outputs first.")
        }
        val violations = files.flatMap { file ->
            MockFileVerifier.findViolations(file).map { entry -> "${file.name}: $entry" }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Mock files found in packaged output (${violations.size}):\n" +
                    violations.joinToString("\n") { "  - $it" },
            )
        }
        logger.lifecycle("verifyNoMockFiles: no mock files in ${files.size} archive(s).")
    }
}
