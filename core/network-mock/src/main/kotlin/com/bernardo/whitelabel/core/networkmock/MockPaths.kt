package com.bernardo.whitelabel.core.networkmock

/** Path helpers for files under `mocks/`. All paths are relative to `mocks/` with forward slashes. */
internal object MockPaths {

    /** `true` when any segment of [path] starts with `.`. */
    fun isHidden(path: String): Boolean = path.split('/').any { it.startsWith(".") }
}
