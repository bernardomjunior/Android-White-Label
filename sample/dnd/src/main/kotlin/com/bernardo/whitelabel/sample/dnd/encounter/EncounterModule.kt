package com.bernardo.whitelabel.sample.dnd.encounter

import com.bernardo.whitelabel.sample.dnd.encounter.presentation.EncounterViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the encounter builder feature. Included by `dndModule`. */
internal val encounterModule = module {
    viewModelOf(::EncounterViewModel)
}
