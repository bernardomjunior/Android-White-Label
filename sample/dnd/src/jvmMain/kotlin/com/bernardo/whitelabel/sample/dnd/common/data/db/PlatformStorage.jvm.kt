package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module
import java.io.File

/** Per-user data folder of the Desktop app: `~/.white-label-sample` on Linux, macOS and Windows. */
private fun dataDirectory(): File = File(System.getProperty("user.home"), ".white-label-sample").apply { mkdirs() }

internal actual val platformStorageModule = module {
    single<DndDatabase> {
        Room.databaseBuilder<DndDatabase>(name = File(dataDirectory(), DATABASE_FILE_NAME).absolutePath)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
    single<DataStore<Preferences>> {
        createSettingsDataStore { File(dataDirectory(), SETTINGS_FILE_NAME).absolutePath }
    }
}
