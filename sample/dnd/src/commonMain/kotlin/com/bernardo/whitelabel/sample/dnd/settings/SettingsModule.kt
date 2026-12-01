package com.bernardo.whitelabel.sample.dnd.settings

import com.bernardo.whitelabel.sample.dnd.settings.presentation.SettingsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the settings feature. Included by `dndModule`. */
internal val settingsModule = module {
    viewModelOf(::SettingsViewModel)
}
