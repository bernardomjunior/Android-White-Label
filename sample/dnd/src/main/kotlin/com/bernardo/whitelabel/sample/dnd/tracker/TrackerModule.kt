package com.bernardo.whitelabel.sample.dnd.tracker

import com.bernardo.whitelabel.sample.dnd.tracker.data.CombatRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.presentation.TrackerViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Koin bindings of the combat tracker feature. Included by `dndModule`. */
internal val trackerModule = module {
    single<CombatRepository> { CombatRepositoryImpl(get()) }
    // Written out because the ViewModel has a parameter with a default (the die roll).
    viewModel { TrackerViewModel(repository = get(), monsters = get(), characters = get()) }
}
