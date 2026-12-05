package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath
import org.koin.core.module.Module

/**
 * Bindings that need the platform: the [DndDatabase] (a file in the app's data folder) and the
 * settings `DataStore<Preferences>`. Android uses the application context (Koin's `androidContext`),
 * Desktop uses a folder in the user's home directory.
 */
internal expect val platformStorageModule: Module

internal const val DATABASE_FILE_NAME = "dnd.db"
internal const val SETTINGS_FILE_NAME = "dnd_settings.preferences_pb"

/** A preferences DataStore stored in the file at the path returned by [producePath]. */
internal fun createSettingsDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { producePath().toPath() })
