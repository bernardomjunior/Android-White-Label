package com.bernardo.whitelabel.core.network.mock

/** Path helpers for files under `mocks/`. All paths are relative to `mocks/` with forward slashes. */
internal object MockPaths {

    const val BODY_FILE_SUFFIX = ".body.json"

    /** `true` for `*.body.json` files, which hold payloads and are never parsed as mocks. */
    fun isBodyFile(path: String): Boolean = path.endsWith(BODY_FILE_SUFFIX)

    /** `true` when any segment of [path] starts with `.`. */
    fun isHidden(path: String): Boolean = path.split('/').any { it.startsWith(".") }

    /**
     * Resolves [relative] against the folder of [mockPath]. Supports `./` and `../`.
     * Returns `null` when the result would leave `mocks/`, or when [relative] is absolute
     * or uses backslashes.
     */
    fun resolve(mockPath: String, relative: String): String? {
        if (relative.isBlank() || relative.startsWith("/") || '\\' in relative || ':' in relative) return null

        val segments = ArrayDeque(mockPath.split('/').dropLast(1).filter { it.isNotEmpty() })
        for (segment in relative.split('/')) {
            when (segment) {
                "", "." -> Unit
                ".." -> if (segments.isEmpty()) return null else segments.removeLast()
                else -> segments.addLast(segment)
            }
        }
        return segments.joinToString("/").ifEmpty { null }
    }
}
