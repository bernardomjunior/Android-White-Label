package com.bernardo.whitelabel.sample.dnd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.sample.dnd.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** App-wide state that sits above every destination: the color mode. */
class AppViewModel(
    settings: SettingsRepository,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> =
        settings.themeMode.stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.System)
}
