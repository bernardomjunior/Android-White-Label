package com.bernardo.whitelabel.sample.dnd.di

import com.bernardo.whitelabel.core.network.MockFileSource
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/**
 * Gives the network mock engine the mock files of this project (`sample/dnd/mocks/`), read as Compose
 * resources under `files/mocks/`. They are packaged only in builds made with `USE_MOCK_NETWORK=true`,
 * and nothing reads them otherwise.
 */
internal class ResourceMockFileSource(
    private val json: Json = Json,
) : MockFileSource {

    override suspend fun listMockFiles(): List<String> =
        json.decodeFromString(ListSerializer(String.serializer()), read(INDEX_FILE))

    override suspend fun read(path: String): String = Res.readBytes("$ROOT/$path").decodeToString()

    private companion object {
        const val ROOT = "files/mocks"
        const val INDEX_FILE = "index.json"
    }
}
