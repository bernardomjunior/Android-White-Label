package com.bernardo.whitelabel.desktop

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.bernardo.whitelabel.shared.App

/**
 * Desktop (Windows and Linux) entry point. Kept thin: all UI and setup live in `:shared`.
 */
fun main() = application {
    // The window title will come from the brand configuration once that layer exists.
    Window(onCloseRequest = ::exitApplication, title = "") {
        App()
    }
}
