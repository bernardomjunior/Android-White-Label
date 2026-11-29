package com.bernardo.whitelabel.core.network.mock

/** Reads mock files. Paths are relative to `mocks/` with forward slashes. */
internal interface MockFileSource {
    /** Every `.json` file under `mocks/` (mocks and `*.body.json` files), read from the generated index. */
    suspend fun listMockFiles(): List<String>

    suspend fun read(path: String): String
}
