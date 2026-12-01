package com.bernardo.whitelabel.shared

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.sample.dnd.DndApp

/**
 * Root composable shared by every platform entry point. Koin must be started first (see `initKoin`).
 * It starts the D&D sample app, which applies the brand theme itself.
 */
@Composable
fun App(modifier: Modifier = Modifier) {
    DndApp(modifier = modifier)
}
