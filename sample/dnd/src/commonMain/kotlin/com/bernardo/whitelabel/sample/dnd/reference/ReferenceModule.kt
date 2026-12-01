package com.bernardo.whitelabel.sample.dnd.reference

import com.bernardo.whitelabel.sample.dnd.reference.data.ReferenceRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceDetailViewModel
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the reference feature. Included by `dndModule`. */
internal val referenceModule = module {
    single<ReferenceRepository> { ReferenceRepositoryImpl(get()) }
    viewModelOf(::ReferenceViewModel)
    viewModel { (kind: ReferenceKind, index: String) -> ReferenceDetailViewModel(kind, index, get()) }
}
