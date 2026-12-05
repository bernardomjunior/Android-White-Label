package com.bernardo.whitelabel.core.networkmock

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MockRepositoryTest {

    private fun repository(files: Map<String, String>, logger: RecordingLogger = RecordingLogger(), strict: Boolean = false) =
        MockRepository(FakeMockFileSource(files), MockParser(), logger, strict)

    @Test
    fun loadsMocksFromTheRootAndNestedFoldersAtAnyDepth() = runTest {
        val repository = repository(
            mapOf(
                "root.json" to mockJson(name = "root", url = "$BASE/root"),
                "users/get-user.json" to mockJson(name = "user", url = "$BASE/user"),
                "folder1/folder1-1/folder1-1-1/some-mock.json" to mockJson(name = "deep", url = "$BASE/deep"),
                "a/b/c/d/e/deeper.json" to mockJson(name = "deeper", url = "$BASE/deeper"),
            ),
        )

        assertEquals(
            setOf("root", "user", "deep", "deeper"),
            repository.mocks().map { it.definition.name }.toSet(),
        )
    }

    @Test
    fun sameFileNameInDifferentFoldersDoesNotClash() = runTest {
        val repository = repository(
            mapOf(
                "users/get.json" to mockJson(name = "users", url = "$BASE/users"),
                "orders/get.json" to mockJson(name = "orders", url = "$BASE/orders"),
            ),
        )

        assertEquals(listOf("orders/get.json", "users/get.json"), repository.mocks().map { it.path })
    }

    @Test
    fun invalidFilesAreSkippedAndLogged() = runTest {
        val logger = RecordingLogger()
        val repository = repository(
            mapOf(
                "good.json" to mockJson(name = "good"),
                "broken.json" to "{ nope",
                "body-file.json" to mockJson(response = """{ "statusCode": 200, "bodyFile": "x.json" }"""),
                "path-only.json" to mockJson(url = "/users"),
            ),
            logger,
        )

        assertEquals(listOf("good"), repository.mocks().map { it.definition.name })
        assertEquals(3, logger.warnings.size)
        assertTrue(logger.warnings.any { "broken.json" in it })
        assertTrue(logger.warnings.any { "body-file.json" in it && "bodyFile" in it })
        assertTrue(logger.warnings.any { "path-only.json" in it && "full URL" in it })
    }

    @Test
    fun strictModeThrowsWithEveryError() = runTest {
        val repository = repository(
            mapOf("a.json" to "{", "b.json" to """{ "name": "incomplete" }""", "ok.json" to mockJson()),
            strict = true,
        )

        val exception = assertFailsWith<InvalidMockFilesException> { repository.mocks() }
        assertEquals(2, exception.errors.size)
    }

    @Test
    fun disabledAndHiddenFilesAreSkipped() = runTest {
        val repository = repository(
            mapOf(
                "off.json" to mockJson(name = "off", extra = """"enabled": false"""),
                ".hidden/mock.json" to mockJson(name = "hidden"),
                "on.json" to mockJson(name = "on"),
            ),
        )

        assertEquals(listOf("on"), repository.mocks().map { it.definition.name })
    }

    @Test
    fun filesAreLoadedOnceAndCached() = runTest {
        val source = FakeMockFileSource(mapOf("a.json" to mockJson()))
        val repository = MockRepository(source, MockParser(), RecordingLogger())

        repository.mocks()
        repository.mocks()

        assertEquals(1, source.listCalls)
        assertEquals(1, source.readCalls)
    }
}
