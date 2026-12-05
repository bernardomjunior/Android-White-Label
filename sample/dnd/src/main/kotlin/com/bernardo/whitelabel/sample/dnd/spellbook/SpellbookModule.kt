package com.bernardo.whitelabel.sample.dnd.spellbook

import com.bernardo.whitelabel.sample.dnd.spellbook.data.SpellRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellDetailViewModel
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellbookViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the spellbook feature. Included by `dndModule`. */
internal val spellbookModule = module {
    single<SpellRepository> { SpellRepositoryImpl(get()) }
    viewModelOf(::SpellbookViewModel)
    viewModel { (index: String) -> SpellDetailViewModel(index, get(), get()) }
}
