package com.bernardo.whitelabel.sample.dnd.bestiary

import com.bernardo.whitelabel.sample.dnd.bestiary.data.MonsterRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryViewModel
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.MonsterDetailViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the bestiary feature. Included by `dndModule`. */
internal val bestiaryModule = module {
    single<MonsterRepository> { MonsterRepositoryImpl(get()) }
    viewModelOf(::BestiaryViewModel)
    viewModel { (index: String) -> MonsterDetailViewModel(index, get(), get()) }
}
