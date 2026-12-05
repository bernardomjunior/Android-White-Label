package com.bernardo.whitelabel.sample.dnd.settings.presentation

import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode

/** Everything the settings screen shows. */
data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.System,
)

sealed interface SettingsAction {
    data class ThemeModeSelected(val mode: ThemeMode) : SettingsAction
}
