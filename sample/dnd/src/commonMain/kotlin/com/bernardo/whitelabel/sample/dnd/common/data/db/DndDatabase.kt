package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor

/** The sample app's local database. Built per platform in `platformStorageModule`. */
@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = true)
@ConstructedBy(DndDatabaseConstructor::class)
internal abstract class DndDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}

// Room's compiler generates the actual objects for each target.
@Suppress("KotlinNoActualForExpect", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
internal expect object DndDatabaseConstructor : RoomDatabaseConstructor<DndDatabase> {
    override fun initialize(): DndDatabase
}
