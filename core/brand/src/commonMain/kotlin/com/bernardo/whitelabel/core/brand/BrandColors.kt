package com.bernardo.whitelabel.core.brand

/** The color tokens of a brand, one set per mode. */
data class BrandColors(
    val light: BrandColorScheme,
    val dark: BrandColorScheme,
)

/**
 * Color roles a brand defines, as ARGB values (`0xFF6750A4`). The UI layer turns them into a
 * Material 3 color scheme. Roles not listed here (surface containers, error colors) use the
 * Material defaults.
 */
data class BrandColorScheme(
    val primary: Long,
    val onPrimary: Long,
    val primaryContainer: Long,
    val onPrimaryContainer: Long,
    val secondary: Long,
    val onSecondary: Long,
    val secondaryContainer: Long,
    val onSecondaryContainer: Long,
    val tertiary: Long,
    val onTertiary: Long,
    val tertiaryContainer: Long,
    val onTertiaryContainer: Long,
    val background: Long,
    val onBackground: Long,
    val surface: Long,
    val onSurface: Long,
    val surfaceVariant: Long,
    val onSurfaceVariant: Long,
    val outline: Long,
)
