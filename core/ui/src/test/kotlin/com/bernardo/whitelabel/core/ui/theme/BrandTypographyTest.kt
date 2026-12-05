package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import kotlin.test.Test
import kotlin.test.assertEquals

class BrandTypographyTest {

    private val fonts = BrandFonts(
        heading = FontFamily.Serif,
        body = FontFamily.Monospace,
        label = FontFamily.SansSerif,
    )

    @Test
    fun eachGroupOfStylesGetsItsFamily() {
        val typography = Typography().withFonts(fonts)

        assertEquals(fonts.heading, typography.headlineMedium.fontFamily)
        assertEquals(fonts.heading, typography.titleLargeEmphasized.fontFamily)
        assertEquals(fonts.body, typography.bodyLarge.fontFamily)
        assertEquals(fonts.body, typography.bodyMediumEmphasized.fontFamily)
        assertEquals(fonts.label, typography.labelLarge.fontFamily)
        assertEquals(fonts.label, typography.labelSmallEmphasized.fontFamily)
    }

    @Test
    fun sizesAndWeightsAreKept() {
        val base = Typography()
        val typography = base.withFonts(fonts)

        assertEquals(base.titleMedium.fontSize, typography.titleMedium.fontSize)
        assertEquals(base.titleMediumEmphasized.fontWeight, typography.titleMediumEmphasized.fontWeight)
        assertEquals(base.bodyLarge.lineHeight, typography.bodyLarge.lineHeight)
    }
}
