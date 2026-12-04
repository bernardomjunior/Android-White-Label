package com.bernardo.whitelabel.core.network

/**
 * Where the mock engine reads its JSON files from. The project (for example `:sample:dnd`) provides it,
 * because the project owns the `mocks/` folder and its packaging. Bind it in Koin.
 *
 * Paths are relative to `mocks/`, with forward slashes. It is only used in mock builds.
 */
interface MockFileSource {

    /** Every `.json` file under `mocks/` at any depth: mock files and `*.body.json` files. */
    suspend fun listMockFiles(): List<String>

    /** The text of one file returned by [listMockFiles]. */
    suspend fun read(path: String): String
}
