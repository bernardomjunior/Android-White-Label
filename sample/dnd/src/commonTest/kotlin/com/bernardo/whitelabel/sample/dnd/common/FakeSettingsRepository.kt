package com.bernardo.whitelabel.sample.dnd.common

import com.bernardo.whitelabel.sample.dnd.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory [SettingsRepository]. */
internal class FakeSettingsRepository(initial: ThemeMode = ThemeMode.System) : SettingsRepository {

    private val mode = MutableStateFlow(initial)

    val current: ThemeMode get() = mode.value

    override val themeMode: Flow<ThemeMode> = mode

    override suspend fun setThemeMode(mode: ThemeMode) {
        this.mode.value = mode
    }
}
