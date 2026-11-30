package com.bernardo.whitelabel.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.shared.health.HealthRoute

/**
 * Root composable shared by every platform entry point. Koin must be started first (see `initKoin`).
 *
 * Shows the network sample screen until the real features exist.
 */
@Composable
fun App(modifier: Modifier = Modifier) {
    MaterialTheme {
        Surface(modifier = modifier.fillMaxSize()) {
            HealthRoute()
        }
    }
}
