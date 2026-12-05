package com.bernardo.whitelabel.sample.dnd.favorites

import com.bernardo.whitelabel.sample.dnd.favorites.presentation.FavoritesViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** Koin bindings of the favorites feature. Included by `dndModule`. */
internal val favoritesModule = module {
    viewModelOf(::FavoritesViewModel)
}
