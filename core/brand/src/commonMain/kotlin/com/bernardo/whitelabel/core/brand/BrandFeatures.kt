package com.bernardo.whitelabel.core.brand

/**
 * Which top-level parts of the app a brand ships. The app builds its navigation from these flags,
 * so enabling or disabling a feature never touches feature code.
 */
data class BrandFeatures(
    val bestiary: Boolean = true,
    val spellbook: Boolean = true,
    val reference: Boolean = true,
    val characters: Boolean = true,
    val favorites: Boolean = true,
    val settings: Boolean = true,
)
