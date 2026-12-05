package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

internal actual val platformStorageModule = module {
    single<DndDatabase> {
        val context = androidContext()
        Room.databaseBuilder<DndDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_FILE_NAME).absolutePath,
        )
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single<DataStore<Preferences>> {
        val context = androidContext()
        createSettingsDataStore { context.filesDir.resolve(SETTINGS_FILE_NAME).absolutePath }
    }
}
