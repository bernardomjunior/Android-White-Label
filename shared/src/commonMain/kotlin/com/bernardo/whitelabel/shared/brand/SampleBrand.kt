package com.bernardo.whitelabel.shared.brand

import com.bernardo.whitelabel.core.brand.BrandColorScheme
import com.bernardo.whitelabel.core.brand.BrandColors
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.brand.BrandFeatures

/**
 * The brand this repository ships with: placeholder values for the sample app. A fork replaces
 * this object (and nothing in feature code) to become another brand.
 */
internal object SampleBrand : BrandConfig {
    override val appName: String = "Sample Companion"

    // The D&D 5e API, 2014 ruleset. Mock files in shared/mocks/ use paths relative to this URL.
    override val apiBaseUrl: String = "https://www.dnd5eapi.co/api/2014"

    // Which tabs this brand ships. A fork turns a feature off here; no feature code changes.
    override val features: BrandFeatures = BrandFeatures(
        bestiary = true,
        spellbook = true,
        reference = true,
        characters = true,
        encounters = true,
        favorites = true,
        settings = true,
    )

    override val colors: BrandColors = BrandColors(
        light = BrandColorScheme(
            primary = 0xFF6B4EA0,
            onPrimary = 0xFFFFFFFF,
            primaryContainer = 0xFFEADDFF,
            onPrimaryContainer = 0xFF25005A,
            secondary = 0xFF625B71,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFE8DEF8,
            onSecondaryContainer = 0xFF1D192B,
            tertiary = 0xFF7D5260,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFFFD8E4,
            onTertiaryContainer = 0xFF31111D,
            background = 0xFFFEF7FF,
            onBackground = 0xFF1D1B20,
            surface = 0xFFFEF7FF,
            onSurface = 0xFF1D1B20,
            surfaceVariant = 0xFFE7E0EC,
            onSurfaceVariant = 0xFF49454F,
            outline = 0xFF7A757F,
        ),
        dark = BrandColorScheme(
            primary = 0xFFD0BCFF,
            onPrimary = 0xFF381E72,
            primaryContainer = 0xFF4F378B,
            onPrimaryContainer = 0xFFEADDFF,
            secondary = 0xFFCCC2DC,
            onSecondary = 0xFF332D41,
            secondaryContainer = 0xFF4A4458,
            onSecondaryContainer = 0xFFE8DEF8,
            tertiary = 0xFFEFB8C8,
            onTertiary = 0xFF492532,
            tertiaryContainer = 0xFF633B48,
            onTertiaryContainer = 0xFFFFD8E4,
            background = 0xFF141218,
            onBackground = 0xFFE6E0E9,
            surface = 0xFF141218,
            onSurface = 0xFFE6E0E9,
            surfaceVariant = 0xFF49454F,
            onSurfaceVariant = 0xFFCAC4D0,
            outline = 0xFF938F99,
        ),
    )
}
