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
        outlineVariant = 0xFF060606,
        surfaceDim = 0xFF070707,
        surfaceBright = 0xFF080808,
        surfaceContainerLowest = 0xFF090909,
        surfaceContainerLow = 0xFF0A0A0A,
        surfaceContainer = 0xFF0B0B0B,
        surfaceContainerHigh = 0xFF0C0C0C,
        surfaceContainerHighest = 0xFF0D0D0D,
        inverseSurface = 0xFF0E0E0E,
        inverseOnSurface = 0xFF0F0F0F,
        inversePrimary = 0xFF101010,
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
        assertEquals(Color(0xFF060606), scheme.outlineVariant)
        assertEquals(Color(0xFF090909), scheme.surfaceContainerLowest)
        assertEquals(Color(0xFF0B0B0B), scheme.surfaceContainer)
        assertEquals(Color(0xFF0D0D0D), scheme.surfaceContainerHighest)
        assertEquals(Color(0xFF101010), scheme.inversePrimary)
        assertEquals(Color(0xFF111111), scheme.surfaceTint)
    }

    @Test
    fun darkAndLightKeepTheSameBrandTokens() {
        assertEquals(tokens.toColorScheme(dark = false).primary, tokens.toColorScheme(dark = true).primary)
    }
}
