package com.bernardo.whitelabel.buildlogic.guard

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.provider.Property

/** Settings of the `whitelabel.mock-guard` plugin. */
abstract class MockGuardExtension {
    /** `true` when the `USE_MOCK_NETWORK` environment variable is `true`. Default `false`. */
    abstract val useMockNetwork: Property<Boolean>

    /** Packaged outputs that `verifyNoMockFiles` inspects. Set by the application module. */
    abstract val archives: ConfigurableFileCollection
}

/**
 * Applied to the application modules (`:app`, `:desktopApp`). Adds the `mockGuard` extension and two tasks:
 * - `guardMockRelease`: fails when `USE_MOCK_NETWORK=true`. The module hooks it into its release and
 *   distribution tasks.
 * - `verifyNoMockFiles`: fails when `mockGuard.archives` contain mock files.
 */
class MockGuardPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val extension = project.extensions.create("mockGuard", MockGuardExtension::class.java)
        extension.useMockNetwork.convention(
            project.providers.environmentVariable(USE_MOCK_NETWORK)
                .map { it.trim().equals("true", ignoreCase = true) }
                .orElse(false),
        )

        project.tasks.register(GUARD_TASK_NAME, GuardMockReleaseTask::class.java) {
            group = "mocks"
            description = "Fails when USE_MOCK_NETWORK=true. Required by release and distribution tasks."
            useMockNetwork.set(extension.useMockNetwork)
        }
        project.tasks.register(VERIFY_TASK_NAME, VerifyNoMockFilesTask::class.java) {
            group = "mocks"
            description = "Fails when the packaged release outputs contain mock files."
            archives.from(extension.archives)
        }
    }

    companion object {
        const val USE_MOCK_NETWORK = "USE_MOCK_NETWORK"
        const val GUARD_TASK_NAME = "guardMockRelease"
        const val VERIFY_TASK_NAME = "verifyNoMockFiles"
    }
}
