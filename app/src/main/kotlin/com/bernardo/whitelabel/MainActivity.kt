package com.bernardo.whitelabel

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bernardo.whitelabel.sample.dnd.App

/**
 * Android entry point. Kept thin: all UI and setup live in `:sample:dnd`.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { App(onDarkThemeChange = ::applySystemBars) }
    }

    /**
     * Draws the app behind transparent system bars, with icons that contrast with the theme the
     * app shows, which the user can set apart from the system's. The system buttons then sit on
     * the app's own navigation bar, in its color.
     */
    private fun applySystemBars(darkTheme: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
            // Not `auto`: with three-button navigation Android would lay its own shade over the bar.
            navigationBarStyle = if (darkTheme) {
                SystemBarStyle.dark(Color.TRANSPARENT)
            } else {
                SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
            },
        )
    }
}
