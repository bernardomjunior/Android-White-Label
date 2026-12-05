package com.bernardo.whitelabel.core.networkmock

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MockPathsTest {

    @Test
    fun detectsHiddenFiles() {
        assertTrue(MockPaths.isHidden(".git/a.json"))
        assertTrue(MockPaths.isHidden("a/.b.json"))
        assertFalse(MockPaths.isHidden("a/b.json"))
    }
}
