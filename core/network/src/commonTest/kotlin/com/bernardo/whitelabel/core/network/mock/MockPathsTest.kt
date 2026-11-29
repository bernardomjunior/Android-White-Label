package com.bernardo.whitelabel.core.network.mock

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MockPathsTest {

    @Test
    fun resolvesRelativeToTheMockFolder() {
        assertEquals("users/user.body.json", MockPaths.resolve("users/get.json", "user.body.json"))
        assertEquals("users/bodies/user.body.json", MockPaths.resolve("users/get.json", "./bodies/user.body.json"))
        assertEquals("shared/user.body.json", MockPaths.resolve("a/b/get.json", "../../shared/user.body.json"))
        assertEquals("user.body.json", MockPaths.resolve("get.json", "user.body.json"))
    }

    @Test
    fun rejectsPathsOutsideMocks() {
        assertNull(MockPaths.resolve("get.json", "../user.body.json"))
        assertNull(MockPaths.resolve("a/get.json", "../../user.body.json"))
        assertNull(MockPaths.resolve("a/get.json", "/etc/user.body.json"))
        assertNull(MockPaths.resolve("a/get.json", "..\\user.body.json"))
        assertNull(MockPaths.resolve("a/get.json", "C:/user.body.json"))
        assertNull(MockPaths.resolve("a/get.json", ".."))
    }

    @Test
    fun detectsBodyAndHiddenFiles() {
        assertTrue(MockPaths.isBodyFile("a/user.body.json"))
        assertFalse(MockPaths.isBodyFile("a/user.json"))
        assertTrue(MockPaths.isHidden(".git/a.json"))
        assertTrue(MockPaths.isHidden("a/.b.json"))
        assertFalse(MockPaths.isHidden("a/b.json"))
    }
}
