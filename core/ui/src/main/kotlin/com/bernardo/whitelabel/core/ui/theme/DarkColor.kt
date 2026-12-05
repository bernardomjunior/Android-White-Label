package com.bernardo.whitelabel.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/** Whether light icons read better than dark ones on this ARGB color. */
fun isDarkColor(argb: Long): Boolean = Color(argb).luminance() < DarkLuminanceLimit

/** The luminance at which white and black have the same contrast against a color. */
private const val DarkLuminanceLimit = 0.18f
