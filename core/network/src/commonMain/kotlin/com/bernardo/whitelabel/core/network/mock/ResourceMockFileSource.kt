package com.bernardo.whitelabel.core.network.mock

import com.bernardo.whitelabel.core.network.mock.resources.Res
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/**
 * Reads mocks packaged as Compose resources under `files/mocks/`.
 * They exist only in builds made with `USE_MOCK_NETWORK=true`.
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
