package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.bernardo.whitelabel.core.brand.BrandConfig

/**
 * The app theme: Material 3 Expressive with the brand's color tokens and the expressive motion
 * scheme. Feature code reads colors, shapes and typography only through `MaterialTheme`.
 */
@Composable
fun BrandTheme(
    brand: BrandConfig,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(brand, darkTheme) {
        val tokens = if (darkTheme) brand.colors.dark else brand.colors.light
        tokens.toColorScheme(darkTheme)
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
