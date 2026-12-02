package com.bernardo.whitelabel.sample.dnd

import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.sample.dnd.bestiary.bestiaryModule
import com.bernardo.whitelabel.sample.dnd.character.characterModule
import com.bernardo.whitelabel.sample.dnd.common.data.FavoriteRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.common.data.SettingsRepositoryImpl
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.dnd.common.data.cache.OfflineTracker
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import com.bernardo.whitelabel.sample.dnd.common.data.db.FavoriteDao
import com.bernardo.whitelabel.sample.dnd.common.data.db.platformStorageModule
import com.bernardo.whitelabel.sample.dnd.common.data.originOf
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.OfflineStatus
import com.bernardo.whitelabel.sample.dnd.common.domain.SettingsRepository
import com.bernardo.whitelabel.sample.dnd.encounter.encounterModule
import com.bernardo.whitelabel.sample.dnd.favorites.favoritesModule
import com.bernardo.whitelabel.sample.dnd.reference.referenceModule
import com.bernardo.whitelabel.sample.dnd.settings.settingsModule
import com.bernardo.whitelabel.sample.dnd.spellbook.spellbookModule
import com.bernardo.whitelabel.sample.dnd.tracker.trackerModule
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import kotlin.time.Clock

/**
 * Koin bindings of the D&D sample app. The only thing `:shared` loads from this module; it
 * includes each feature's own module and the platform storage. Needs a `NetworkClient` and a
 * `NetworkConfig` (from `:core:network`), and on Android an application context (`androidContext`).
 *
 * @param cache how API responses are cached (turn it off in mock builds).
 */
fun dndModule(cache: DndCacheConfig = DndCacheConfig()): Module = module {
    includes(platformStorageModule)
    single<CachedResponseDao> { get<DndDatabase>().cachedResponseDao() }
    single { OfflineTracker() }
    single<OfflineStatus> { get<OfflineTracker>() }
    single {
        SrdApi(
            client = get(),
            cache = get(),
            offline = get(),
            origin = originOf(get<NetworkConfig>().baseUrl),
            config = cache,
            now = { Clock.System.now().toEpochMilliseconds() },
        )
    }
    single<FavoriteDao> { get<DndDatabase>().favoriteDao() }
    single<FavoriteRepository> { FavoriteRepositoryImpl(get(), now = { Clock.System.now().toEpochMilliseconds() }) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    viewModelOf(::AppViewModel)
    includes(bestiaryModule, spellbookModule, referenceModule, characterModule, encounterModule, trackerModule, favoritesModule, settingsModule)
}
