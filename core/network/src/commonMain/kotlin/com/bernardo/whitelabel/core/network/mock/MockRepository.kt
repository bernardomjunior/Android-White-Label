package com.bernardo.whitelabel.core.network.mock

import com.bernardo.whitelabel.core.common.logging.AppLogger
import com.bernardo.whitelabel.core.common.result.DataResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Thrown in strict mode when mock files are invalid. */
internal class InvalidMockFilesException(val errors: List<String>) :
    IllegalStateException("Invalid mock files:\n" + errors.joinToString("\n"))

/**
 * Loads, validates and caches mock definitions from a [MockFileSource]. Loading happens once,
 * on first use. Invalid files are skipped and logged, or thrown together when [strict] is `true`.
 */
internal class MockRepository(
    private val source: MockFileSource,
    private val parser: MockParser,
    private val logger: AppLogger,
    private val strict: Boolean = false,
) {

    private val mutex = Mutex()
    private var cache: List<LoadedMock>? = null

    suspend fun mocks(): List<LoadedMock> = mutex.withLock {
        cache ?: load().also { cache = it }
    }

    suspend fun readBody(path: String): String = source.read(path)

    private suspend fun load(): List<LoadedMock> {
        val files = source.listMockFiles().filterNot(MockPaths::isHidden).filter { it.endsWith(".json") }
        val available = files.toSet()
        val errors = mutableListOf<String>()

        val mocks = files.filterNot(MockPaths::isBodyFile).mapNotNull { path ->
            val result = try {
                parser.parse(path, source.read(path))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                DataResult.Failure("Mock file could not be read: ${exception.message}")
            }
            when (result) {
                is DataResult.Failure -> {
                    errors += "$path: ${result.error}"
                    null
                }
                is DataResult.Success -> {
                    val bodyFile = result.value.bodyFilePath
                    if (bodyFile != null && bodyFile !in available) {
                        errors += "$path: \"response.bodyFile\" not found: $bodyFile"
                        null
                    } else {
                        result.value
                    }
                }
            }
        }

        if (errors.isNotEmpty()) {
            if (strict) throw InvalidMockFilesException(errors)
            errors.forEach { logger.warn(TAG, "Skipped $it") }
        }

        val enabled = mocks.filter { it.definition.enabled }
        logger.info(TAG, "Loaded ${enabled.size} mock(s) from ${files.size} file(s)")
        return enabled
    }

    private companion object {
        const val TAG = "MockRepository"
    }
}
