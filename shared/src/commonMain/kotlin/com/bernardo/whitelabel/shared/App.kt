package com.bernardo.whitelabel.shared

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Root composable shared by every platform entry point.
 *
 * Placeholder: it only draws an empty themed surface until the sample screen is added.
 */
@Composable
fun App(modifier: Modifier = Modifier) {
    MaterialTheme {
        Surface(modifier = modifier.fillMaxSize()) {
            Text("test")
        }
    }
}
