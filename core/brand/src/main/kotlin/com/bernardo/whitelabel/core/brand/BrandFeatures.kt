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
    /** The encounter builder, opened from a button on the bestiary screen (so it needs [bestiary]). */
    val encounters: Boolean = true,
    val favorites: Boolean = true,
    val settings: Boolean = true,
)
