package com.bernardo.whitelabel.buildlogic.guard

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MockFileVerifierTest {

    private val root: File = createTempDirectory("mock-verifier-test").toFile()

    @AfterTest
    fun cleanUp() {
        root.deleteRecursively()
    }

    private fun archive(name: String, vararg entries: String): File {
        val file = root.resolve(name)
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { entry ->
                zip.putNextEntry(ZipEntry(entry))
                zip.write("x".toByteArray())
                zip.closeEntry()
            }
        }
        return file
    }

    @Test
    fun cleanArchiveHasNoViolations() {
        val apk = archive("app.apk", "classes.dex", "assets/composeResources/pkg/files/other.txt")

        assertTrue(MockFileVerifier.findViolations(apk).isEmpty())
    }

    @Test
    fun findsMockFilesAndTheIndexInAnApk() {
        val apk = archive(
            "app.apk",
            "classes.dex",
            "assets/composeResources/pkg/files/mocks/index.json",
            "assets/composeResources/pkg/files/mocks/users/get-user-200.json",
        )

        assertEquals(
            listOf(
                "assets/composeResources/pkg/files/mocks/index.json",
                "assets/composeResources/pkg/files/mocks/users/get-user-200.json",
            ),
            MockFileVerifier.findViolations(apk),
        )
    }

    @Test
    fun findsMockFilesInABundleAndInAJar() {
        val aab = archive("app.aab", "base/assets/composeResources/pkg/files/mocks/index.json")
        val jar = archive("network.jar", "composeResources/pkg/files/mocks/health/get-health-200.json")

        assertEquals(1, MockFileVerifier.findViolations(aab).size)
        assertEquals(1, MockFileVerifier.findViolations(jar).size)
    }

    @Test
    fun otherIndexJsonFilesAreNotViolations() {
        val jar = archive("lib.jar", "META-INF/index.json", "docs/index.json")

        assertTrue(MockFileVerifier.findViolations(jar).isEmpty())
    }

    @Test
    fun missingFileHasNoViolations() {
        assertTrue(MockFileVerifier.findViolations(root.resolve("missing.apk")).isEmpty())
    }

    @Test
    fun generatedBuildFlagsSourceHoldsTheConstant() {
        val source = GenerateBuildFlagsTask.source("com.example.app", useMockNetwork = true)

        assertTrue("package com.example.app" in source)
        assertTrue("const val USE_MOCK_NETWORK: Boolean = true" in source)
    }
}
