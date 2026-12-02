package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.brand.BrandPaper

/**
 * The app theme: Material 3 Expressive with the brand's color tokens, the brand's fonts (see
 * [LocalBrandFonts]) and the expressive motion scheme. Feature code reads colors, shapes and
 * typography only through `MaterialTheme`.
 */
@Composable
fun BrandTheme(
    brand: BrandConfig,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val tokens = if (darkTheme) brand.colors.dark else brand.colors.light
    val colorScheme = remember(tokens, darkTheme) { tokens.toColorScheme(darkTheme) }
    val fonts = LocalBrandFonts.current
    val baseTypography = MaterialTheme.typography
    val typography = remember(fonts, baseTypography) {
        if (fonts == null) baseTypography else baseTypography.withFonts(fonts)
    }
    CompositionLocalProvider(LocalPaper provides tokens.paper) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

/** The paper texture of the current brand and mode, read by `PageBackground`. */
internal val LocalPaper = staticCompositionLocalOf<BrandPaper?> { null }
