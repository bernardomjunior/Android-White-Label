package com.bernardo.whitelabel.core.ui.theme

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DarkColorTest {

    @Test
    fun leatherAndBlackAreDark() {
        assertTrue(isDarkColor(0xFF4A2F1B))
        assertTrue(isDarkColor(0xFF000000))
    }

    @Test
    fun parchmentAndWhiteAreNot() {
        assertFalse(isDarkColor(0xFFE8D6A9))
        assertFalse(isDarkColor(0xFFFFFFFF))
    }
}
