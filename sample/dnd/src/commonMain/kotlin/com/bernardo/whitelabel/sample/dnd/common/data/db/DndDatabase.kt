package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseDao
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity

/**
 * The sample app's local database. Built per platform in `platformStorageModule`.
 *
 * Version history: 1 = favorites; 2 = adds the `cached_responses` table (automatic migration,
 * schemas in `sample/dnd/schemas/`).
 */
@Database(
    entities = [FavoriteEntity::class, CachedResponseEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
@ConstructedBy(DndDatabaseConstructor::class)
internal abstract class DndDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cachedResponseDao(): CachedResponseDao
}

// Room's compiler generates the actual objects for each target.
@Suppress("KotlinNoActualForExpect", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect object DndDatabaseConstructor : RoomDatabaseConstructor<DndDatabase> {
    override fun initialize(): DndDatabase
}
