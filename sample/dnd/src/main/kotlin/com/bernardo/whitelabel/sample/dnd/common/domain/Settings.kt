package com.bernardo.whitelabel.sample.dnd.common.domain

import kotlinx.coroutines.flow.Flow

/** Which color mode the app uses. [System] follows the device setting. */
enum class ThemeMode { System, Light, Dark }

/** The user's settings, kept across launches. */
interface SettingsRepository {

    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}
