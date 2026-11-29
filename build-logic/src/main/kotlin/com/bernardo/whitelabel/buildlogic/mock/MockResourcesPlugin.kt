package com.bernardo.whitelabel.buildlogic.mock

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Property

/** Settings of the `whitelabel.mock-resources` plugin. */
abstract class MockResourcesExtension {
    /** `true` when the `USE_MOCK_NETWORK` environment variable is `true`. Default `false`. */
    abstract val useMockNetwork: Property<Boolean>
}

/**
 * Adds the `mockResources` extension and the `generateMockResources` task, which turns
 * `<project>/mocks/` into `build/generated/mockResources/files/mocks/` plus `index.json`.
 *
 * The plugin never registers the output as a resource directory: the module's build script
 * does that, and only when [MockResourcesExtension.useMockNetwork] is `true`.
 */
class MockResourcesPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val extension = project.extensions.create("mockResources", MockResourcesExtension::class.java)
        extension.useMockNetwork.convention(
            project.providers.environmentVariable(USE_MOCK_NETWORK)
                .map { it.trim().equals("true", ignoreCase = true) }
                .orElse(false),
        )

        project.tasks.register(TASK_NAME, GenerateMockResourcesTask::class.java) {
            group = "mocks"
            description = "Copies mocks/ into a Compose resources directory and generates index.json."
            mocksDirectory.convention(project.layout.projectDirectory.dir("mocks"))
            outputDirectory.convention(project.layout.buildDirectory.dir("generated/mockResources"))
        }

        // The Compose plugin's Android asset copy keeps files from earlier runs in its output. Without this,
        // mock files from a USE_MOCK_NETWORK=true build would still be packaged after switching back to live.
        project.tasks
            .matching { it.name.startsWith("copy") && it.name.endsWith("ComposeResourcesToAndroidAssets") }
            .configureEach {
                val previousOutputs = outputs.files
                doFirst { previousOutputs.forEach { it.deleteRecursively() } }
            }
    }

    companion object {
        const val USE_MOCK_NETWORK = "USE_MOCK_NETWORK"
        const val TASK_NAME = "generateMockResources"
    }
}
