package com.bernardo.whitelabel.sample.dnd

import com.bernardo.whitelabel.sample.dnd.bestiary.bestiaryModule
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.spellbook.spellbookModule
import org.koin.dsl.module

/**
 * Koin bindings of the D&D sample app. The only thing `:shared` loads from this module; it
 * includes each feature's own module. Needs a `NetworkClient` (from `:core:network`).
 */
val dndModule = module {
    single { SrdApi(get()) }
    includes(bestiaryModule, spellbookModule)
}
