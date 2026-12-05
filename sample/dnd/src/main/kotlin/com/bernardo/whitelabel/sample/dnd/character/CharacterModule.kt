package com.bernardo.whitelabel.sample.dnd.character

import com.bernardo.whitelabel.sample.dnd.character.data.CharacterOptionsRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.character.data.CharacterRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.presentation.CharacterBuilderViewModel
import com.bernardo.whitelabel.sample.dnd.character.presentation.CharacterSheetViewModel
import com.bernardo.whitelabel.sample.dnd.character.presentation.CharactersViewModel
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/** Koin bindings of the character builder feature. Included by `dndModule`. */
internal val characterModule = module {
    single<CharacterRepository> {
        CharacterRepositoryImpl(get<DndDatabase>().characterDao(), now = { Clock.System.now().toEpochMilliseconds() })
    }
    single<CharacterOptionsRepository> { CharacterOptionsRepositoryImpl(get()) }
    viewModelOf(::CharactersViewModel)
    viewModelOf(::CharacterBuilderViewModel)
    viewModel { (id: Long) -> CharacterSheetViewModel(id, get()) }
}
