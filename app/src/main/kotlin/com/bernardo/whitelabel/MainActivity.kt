package com.bernardo.whitelabel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.bernardo.whitelabel.shared.App

/**
 * Android entry point. Kept thin: all UI and setup live in `:shared`.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
