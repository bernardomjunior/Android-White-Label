package com.bernardo.whitelabel.buildlogic.mock

import java.io.File

/**
 * Build-time logic that turns the plain `mocks/` folder into a Compose resources directory.
 *
 * Output layout (a Compose resources root):
 * ```
 * <output>/files/mocks/<relative path of every mock file>
 * <output>/files/mocks/index.json   (JSON array of the relative paths)
 * ```
 */
object MockResources {

    /** Name of the generated index. Reserved: a file with this name in the root of `mocks/` is an error. */
    const val INDEX_FILE_NAME = "index.json"

    /** Folder inside the Compose resources root where mocks are copied. */
    const val RESOURCE_FOLDER = "files/mocks"

    /**
     * Lists every `.json` file under [mocksDirectory] at any depth, as paths relative to it
     * with forward slashes, sorted. Hidden files and folders (name starting with `.`) are skipped.
     * Returns an empty list when the folder does not exist.
     */
    fun collect(mocksDirectory: File): List<String> {
        if (!mocksDirectory.isDirectory) return emptyList()

        val paths = mocksDirectory.walkTopDown()
            .onEnter { directory -> directory == mocksDirectory || !directory.name.startsWith(".") }
            .filter { file -> file.isFile && !file.name.startsWith(".") && file.name.endsWith(".json") }
            .map { file -> file.relativeTo(mocksDirectory).invariantSeparatorsPath }
            .sorted()
            .toList()

        require(INDEX_FILE_NAME !in paths) {
            "mocks/$INDEX_FILE_NAME is reserved for the generated index. Rename or move that file."
        }
        return paths
    }

    /** Encodes [paths] as a JSON array of strings. */
    fun indexJson(paths: List<String>): String =
        paths.joinToString(separator = ",\n", prefix = "[\n", postfix = "\n]\n") { "  " + it.toJsonString() }
            .let { if (paths.isEmpty()) "[]\n" else it }

    /**
     * Replaces [outputDirectory] with a copy of every mock file from [mocksDirectory] plus the index.
     * Returns the indexed paths.
     */
    fun generate(mocksDirectory: File, outputDirectory: File): List<String> {
        val paths = collect(mocksDirectory)

        outputDirectory.deleteRecursively()
        val target = outputDirectory.resolve(RESOURCE_FOLDER)
        target.mkdirs()

        paths.forEach { path -> mocksDirectory.resolve(path).copyTo(target.resolve(path), overwrite = true) }
        target.resolve(INDEX_FILE_NAME).writeText(indexJson(paths))
        return paths
    }

    private fun String.toJsonString(): String = buildString {
        append('"')
        this@toJsonString.forEach { char ->
            when {
                char == '"' -> append("\\\"")
                char == '\\' -> append("\\\\")
                char < ' ' -> append("\\u").append(char.code.toString(16).padStart(4, '0'))
                else -> append(char)
            }
        }
        append('"')
    }
}
