package com.bernardo.whitelabel.buildlogic.mock

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.IgnoreEmptyDirectories
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/** Copies the `mocks/` folder into a Compose resources directory and generates `index.json`. */
@CacheableTask
abstract class GenerateMockResourcesTask : DefaultTask() {

    /** Source folder with the mock files. It may not exist. */
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    @get:IgnoreEmptyDirectories
    abstract val mocksDirectory: DirectoryProperty

    /** Compose resources root that receives `files/mocks/...`. */
    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val paths = MockResources.generate(mocksDirectory.get().asFile, outputDirectory.get().asFile)
        logger.info("Packaged ${paths.size} mock file(s) into ${outputDirectory.get().asFile}")
    }
}
