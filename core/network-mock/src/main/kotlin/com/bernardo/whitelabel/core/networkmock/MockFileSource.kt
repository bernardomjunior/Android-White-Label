package com.bernardo.whitelabel.core.networkmock

/** Reads mock files. Paths are relative to `mocks/` with forward slashes. */
internal interface MockFileSource {
    /** Every `.json` mock file under `mocks/`, read from the generated index. */
    suspend fun listMockFiles(): List<String>

    suspend fun read(path: String): String
}
