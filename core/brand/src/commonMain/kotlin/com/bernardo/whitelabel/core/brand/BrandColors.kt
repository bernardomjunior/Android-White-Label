package com.bernardo.whitelabel.core.brand

/** The color tokens of a brand, one set per mode. */
data class BrandColors(
    val light: BrandColorScheme,
    val dark: BrandColorScheme,
)

/**
 * Color roles a brand defines, as ARGB values (`0xFF6750A4`). The UI layer turns them into a
 * Material 3 color scheme. Roles not listed here (such as the error colors) use the Material
 * defaults.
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
    val outlineVariant: Long,
    val surfaceDim: Long,
    val surfaceBright: Long,
    val surfaceContainerLowest: Long,
    val surfaceContainerLow: Long,
    val surfaceContainer: Long,
    val surfaceContainerHigh: Long,
    val surfaceContainerHighest: Long,
    val inverseSurface: Long,
    val inverseOnSurface: Long,
    val inversePrimary: Long,
    /** Makes screen backgrounds look like paper, over [background]. Null keeps them flat. */
    val paper: BrandPaper? = null,
)

/**
 * The tints of a paper texture, as ARGB values. Their alpha sets how strong each effect is.
 *
 * @property stain soft, large blotches.
 * @property grain fibers and specks.
 * @property edge darkening towards the borders of the screen.
 */
data class BrandPaper(
    val stain: Long,
    val grain: Long,
    val edge: Long,
)
