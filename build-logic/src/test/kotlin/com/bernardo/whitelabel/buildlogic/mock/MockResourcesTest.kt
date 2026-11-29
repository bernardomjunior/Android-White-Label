package com.bernardo.whitelabel.buildlogic.mock

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MockResourcesTest {

    private val root: File = createTempDirectory("mock-resources-test").toFile()
    private val mocks = root.resolve("mocks")
    private val output = root.resolve("out")

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    private fun file(path: String, content: String = "{}") {
        val target = mocks.resolve(path)
        target.parentFile.mkdirs()
        target.writeText(content)
    }

    @Test
    fun collectsJsonFilesAtAnyDepthWithForwardSlashesSorted() {
        file("root-mock.json")
        file("users/get-user.json")
        file("folder1/folder1-1/folder1-1-1/some-mock.json")
        file("folder1/folder1-1/folder1-1-1/folder1-1-1-1/deeper.json")
        file("users/bodies/user-list.body.json")

        assertEquals(
            listOf(
                "folder1/folder1-1/folder1-1-1/folder1-1-1-1/deeper.json",
                "folder1/folder1-1/folder1-1-1/some-mock.json",
                "root-mock.json",
                "users/bodies/user-list.body.json",
                "users/get-user.json",
            ),
            MockResources.collect(mocks),
        )
    }

    @Test
    fun ignoresHiddenFilesHiddenFoldersNonJsonFilesAndEmptyFolders() {
        file("visible.json")
        file(".hidden.json")
        file(".git/config.json")
        file("folder/.private/secret.json")
        file("README.md", "notes")
        file("folder/notes.txt", "notes")
        mocks.resolve("empty/inner").mkdirs()

        assertEquals(listOf("visible.json"), MockResources.collect(mocks))
    }

    @Test
    fun sameFileNameInDifferentFoldersIsKept() {
        file("a/mock.json")
        file("b/mock.json")

        assertEquals(listOf("a/mock.json", "b/mock.json"), MockResources.collect(mocks))
    }

    @Test
    fun missingFolderGivesAnEmptyIndex() {
        assertEquals(emptyList(), MockResources.collect(mocks))
        assertEquals("[]\n", MockResources.indexJson(emptyList()))
    }

    @Test
    fun rootIndexJsonIsReserved() {
        file("index.json")

        assertFailsWith<IllegalArgumentException> { MockResources.collect(mocks) }
    }

    @Test
    fun nestedIndexJsonIsAllowed() {
        file("folder/index.json")

        assertEquals(listOf("folder/index.json"), MockResources.collect(mocks))
    }

    @Test
    fun indexJsonEscapesSpecialCharacters() {
        assertEquals("[\n  \"a/b.json\",\n  \"q\\\"uote.json\"\n]\n", MockResources.indexJson(listOf("a/b.json", "q\"uote.json")))
    }

    @Test
    fun generateCopiesFilesAndWritesTheIndex() {
        file("users/get-user.json", """{"name":"user"}""")
        file("a/b/c/deep.json", """{"name":"deep"}""")
        file("README.md", "notes")
        output.resolve("files/mocks/stale.json").apply { parentFile.mkdirs(); writeText("old") }

        val paths = MockResources.generate(mocks, output)

        val target = output.resolve("files/mocks")
        assertEquals(listOf("a/b/c/deep.json", "users/get-user.json"), paths)
        assertEquals("""{"name":"user"}""", target.resolve("users/get-user.json").readText())
        assertEquals("""{"name":"deep"}""", target.resolve("a/b/c/deep.json").readText())
        assertEquals(MockResources.indexJson(paths), target.resolve("index.json").readText())
        assertFalse(target.resolve("README.md").exists())
        assertFalse(target.resolve("stale.json").exists())
        assertTrue(target.resolve("index.json").isFile)
    }
}
