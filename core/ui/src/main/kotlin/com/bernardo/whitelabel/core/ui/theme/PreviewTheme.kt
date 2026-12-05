package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable

/**
 * Brand-less expressive theme for `@Preview` functions, which must not depend on Koin or a real
 * brand. Keeps the experimental Material API opt-in inside `:core:ui`.
 */
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    MaterialExpressiveTheme(
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
