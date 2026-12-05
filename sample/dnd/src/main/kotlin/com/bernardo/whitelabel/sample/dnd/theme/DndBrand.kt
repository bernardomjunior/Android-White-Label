package com.bernardo.whitelabel.sample.dnd.theme

import com.bernardo.whitelabel.core.brand.BrandColorScheme
import com.bernardo.whitelabel.core.brand.BrandColors
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.brand.BrandFeatures
import com.bernardo.whitelabel.core.brand.BrandPaper

/**
 * The brand this repository ships with: placeholder values for the sample app. A fork replaces
 * this object (and nothing in feature code) to become another brand.
 */
internal object SampleBrand : BrandConfig {
    override val appName: String = "Sample Companion"

    // The D&D 5e API, 2014 ruleset. Mock files in sample/dnd/mocks/ use paths relative to this URL.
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

    // An old spellbook look. Light mode is old papyrus with dark red headings and leather brown.
    // Dark mode is carbon paper with antique gold metalwork and a ruby accent.
    override val colors: BrandColors = BrandColors(
        light = BrandColorScheme(
            primary = 0xFF741C13,
            onPrimary = 0xFFFFF8E7,
            primaryContainer = 0xFFF0C9B0,
            onPrimaryContainer = 0xFF3B0A05,
            secondary = 0xFF644222,
            onSecondary = 0xFFFFFFFF,
            secondaryContainer = 0xFFD9BC82,
            onSecondaryContainer = 0xFF2A1805,
            tertiary = 0xFF664A00,
            onTertiary = 0xFFFFFFFF,
            tertiaryContainer = 0xFFEBCF84,
            onTertiaryContainer = 0xFF261A00,
            background = 0xFFE8D6A9,
            onBackground = 0xFF2B1D10,
            surface = 0xFFE8D6A9,
            onSurface = 0xFF2B1D10,
            surfaceVariant = 0xFFD9C490,
            onSurfaceVariant = 0xFF48371F,
            outline = 0xFF76603C,
            outlineVariant = 0xFFC4AC77,
            surfaceDim = 0xFFD2BD8A,
            surfaceBright = 0xFFF3E6C2,
            surfaceContainerLowest = 0xFFF3E6C2,
            surfaceContainerLow = 0xFFE9D8AC,
            surfaceContainer = 0xFFE0CC9B,
            surfaceContainerHigh = 0xFFDAC592,
            surfaceContainerHighest = 0xFFD4BE89,
            inverseSurface = 0xFF3D2E1E,
            inverseOnSurface = 0xFFFBEFD6,
            inversePrimary = 0xFFFFB4A4,
            paper = BrandPaper(
                stain = 0x2E8A5E22,
                grain = 0x2B7A5A28,
                edge = 0x59704814,
            ),
        ),
        dark = BrandColorScheme(
            primary = 0xFFD9AE5F,
            onPrimary = 0xFF3D2A00,
            primaryContainer = 0xFF5C4310,
            onPrimaryContainer = 0xFFFFE2A8,
            secondary = 0xFFC9C3B8,
            onSecondary = 0xFF302E29,
            secondaryContainer = 0xFF44434A,
            onSecondaryContainer = 0xFFE8E4DC,
            tertiary = 0xFFFFB4A8,
            onTertiary = 0xFF5F140E,
            tertiaryContainer = 0xFF7D2A20,
            onTertiaryContainer = 0xFFFFDAD4,
            background = 0xFF1A1B1F,
            onBackground = 0xFFE4E2DD,
            surface = 0xFF1A1B1F,
            onSurface = 0xFFE4E2DD,
            surfaceVariant = 0xFF404147,
            onSurfaceVariant = 0xFFC6C5C8,
            outline = 0xFF8F8F96,
            outlineVariant = 0xFF404147,
            surfaceDim = 0xFF1A1B1F,
            surfaceBright = 0xFF3B3C42,
            surfaceContainerLowest = 0xFF121316,
            surfaceContainerLow = 0xFF202125,
            surfaceContainer = 0xFF25262B,
            surfaceContainerHigh = 0xFF2E2F34,
            surfaceContainerHighest = 0xFF393A40,
            inverseSurface = 0xFFE4E2DD,
            inverseOnSurface = 0xFF303034,
            inversePrimary = 0xFF664A00,
            paper = BrandPaper(
                stain = 0x147F8CA8,
                grain = 0x17C8CCD8,
                edge = 0x80000000,
            ),
        ),
    )
}
