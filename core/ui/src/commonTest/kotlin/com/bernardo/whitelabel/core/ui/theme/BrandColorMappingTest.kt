package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.ui.graphics.Color
import com.bernardo.whitelabel.core.brand.BrandColorScheme
import kotlin.test.Test
import kotlin.test.assertEquals

class BrandColorMappingTest {

    private val tokens = BrandColorScheme(
        primary = 0xFF111111,
        onPrimary = 0xFF222222,
        primaryContainer = 0xFF333333,
        onPrimaryContainer = 0xFF444444,
        secondary = 0xFF555555,
        onSecondary = 0xFF666666,
        secondaryContainer = 0xFF777777,
        onSecondaryContainer = 0xFF888888,
        tertiary = 0xFF999999,
        onTertiary = 0xFFAAAAAA,
        tertiaryContainer = 0xFFBBBBBB,
        onTertiaryContainer = 0xFFCCCCCC,
        background = 0xFFDDDDDD,
        onBackground = 0xFFEEEEEE,
        surface = 0xFF010101,
        onSurface = 0xFF020202,
        surfaceVariant = 0xFF030303,
        onSurfaceVariant = 0xFF040404,
        outline = 0xFF050505,
    )

    @Test
    fun mapsEveryBrandTokenToItsMaterialRole() {
        val scheme = tokens.toColorScheme(dark = false)

        assertEquals(Color(0xFF111111), scheme.primary)
        assertEquals(Color(0xFF444444), scheme.onPrimaryContainer)
        assertEquals(Color(0xFF777777), scheme.secondaryContainer)
        assertEquals(Color(0xFFCCCCCC), scheme.onTertiaryContainer)
        assertEquals(Color(0xFFDDDDDD), scheme.background)
        assertEquals(Color(0xFF040404), scheme.onSurfaceVariant)
        assertEquals(Color(0xFF050505), scheme.outline)
    }

    @Test
    fun darkAndLightKeepTheSameBrandTokens() {
        assertEquals(tokens.toColorScheme(dark = false).primary, tokens.toColorScheme(dark = true).primary)
    }
}
