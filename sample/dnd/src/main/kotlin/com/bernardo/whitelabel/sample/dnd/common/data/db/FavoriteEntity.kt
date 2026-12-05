package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.room.Entity

/**
 * One row of the `favorites` table. [kind] is a `FavoriteKind` name. The API index is called
 * `apiIndex` because `index` is an SQL keyword.
 */
@Entity(tableName = "favorites", primaryKeys = ["kind", "apiIndex"])
internal data class FavoriteEntity(
    val kind: String,
    val apiIndex: String,
    val name: String,
    val level: Int?,
    /** Epoch milliseconds, for newest-first ordering. */
    val addedAt: Long,
)
