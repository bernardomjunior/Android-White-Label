package com.bernardo.whitelabel.sample.dnd

import com.bernardo.whitelabel.sample.dnd.bestiary.bestiaryModule
import com.bernardo.whitelabel.sample.dnd.common.data.FavoriteRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.common.data.SettingsRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import com.bernardo.whitelabel.sample.dnd.common.data.db.FavoriteDao
import com.bernardo.whitelabel.sample.dnd.common.data.db.platformStorageModule
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.dnd.favorites.favoritesModule
import com.bernardo.whitelabel.sample.dnd.settings.settingsModule
import com.bernardo.whitelabel.sample.dnd.spellbook.spellbookModule
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/**
 * Koin bindings of the D&D sample app. The only thing `:shared` loads from this module; it
 * includes each feature's own module and the platform storage. Needs a `NetworkClient` (from
 * `:core:network`), and on Android an application context (`androidContext`).
 */
val dndModule = module {
    includes(platformStorageModule)
    single { SrdApi(get()) }
    single<FavoriteDao> { get<DndDatabase>().favoriteDao() }
    single<FavoriteRepository> { FavoriteRepositoryImpl(get(), now = { Clock.System.now().toEpochMilliseconds() }) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    viewModelOf(::AppViewModel)
    includes(bestiaryModule, spellbookModule, favoritesModule, settingsModule)
}
