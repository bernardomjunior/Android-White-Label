package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

/**
 * The font families of a brand. They are Compose types backed by font resources, so they cannot
 * live in the pure Kotlin `:core:brand`: the module that owns the brand's assets builds them and
 * provides them through [LocalBrandFonts].
 *
 * @param heading display, headline and title styles.
 * @param body running text.
 * @param label buttons, chips, tabs and other small interface text.
 */
data class BrandFonts(
    val heading: FontFamily,
    val body: FontFamily,
    val label: FontFamily,
)

/** The fonts `BrandTheme` applies. Without a value the Material default fonts are kept. */
val LocalBrandFonts = staticCompositionLocalOf<BrandFonts?> { null }

/** This type scale with the brand's families. Sizes, weights and spacing stay as they are. */
internal fun Typography.withFonts(fonts: BrandFonts): Typography {
    fun TextStyle.heading() = copy(fontFamily = fonts.heading)
    fun TextStyle.body() = copy(fontFamily = fonts.body)
    fun TextStyle.label() = copy(fontFamily = fonts.label)

    return copy(
        displayLarge = displayLarge.heading(),
        displayMedium = displayMedium.heading(),
        displaySmall = displaySmall.heading(),
        headlineLarge = headlineLarge.heading(),
        headlineMedium = headlineMedium.heading(),
        headlineSmall = headlineSmall.heading(),
        titleLarge = titleLarge.heading(),
        titleMedium = titleMedium.heading(),
        titleSmall = titleSmall.heading(),
        bodyLarge = bodyLarge.body(),
        bodyMedium = bodyMedium.body(),
        bodySmall = bodySmall.body(),
        labelLarge = labelLarge.label(),
        labelMedium = labelMedium.label(),
        labelSmall = labelSmall.label(),
        displayLargeEmphasized = displayLargeEmphasized.heading(),
        displayMediumEmphasized = displayMediumEmphasized.heading(),
        displaySmallEmphasized = displaySmallEmphasized.heading(),
        headlineLargeEmphasized = headlineLargeEmphasized.heading(),
        headlineMediumEmphasized = headlineMediumEmphasized.heading(),
        headlineSmallEmphasized = headlineSmallEmphasized.heading(),
        titleLargeEmphasized = titleLargeEmphasized.heading(),
        titleMediumEmphasized = titleMediumEmphasized.heading(),
        titleSmallEmphasized = titleSmallEmphasized.heading(),
        bodyLargeEmphasized = bodyLargeEmphasized.body(),
        bodyMediumEmphasized = bodyMediumEmphasized.body(),
        bodySmallEmphasized = bodySmallEmphasized.body(),
        labelLargeEmphasized = labelLargeEmphasized.label(),
        labelMediumEmphasized = labelMediumEmphasized.label(),
        labelSmallEmphasized = labelSmallEmphasized.label(),
    )
}
