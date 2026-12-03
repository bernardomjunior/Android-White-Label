package com.bernardo.whitelabel.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.theme.LocalBrandFonts
import com.bernardo.whitelabel.sample.dnd.DndApp
import com.bernardo.whitelabel.shared.brand.sampleBrandFonts

/**
 * Root composable shared by every platform entry point. Koin must be started first (see `initKoin`).
 * It provides the brand's fonts and starts the D&D sample app, which applies the brand theme itself.
 *
 * @param onDarkThemeChange told whether the app shows its dark theme, at the start and on every
 * change, for platforms that style system UI (status bar icons) to match.
 */
@Composable
fun App(modifier: Modifier = Modifier, onDarkThemeChange: (Boolean) -> Unit = {}) {
    CompositionLocalProvider(LocalBrandFonts provides sampleBrandFonts()) {
        DndApp(modifier = modifier, onDarkThemeChange = onDarkThemeChange)
    }
}
