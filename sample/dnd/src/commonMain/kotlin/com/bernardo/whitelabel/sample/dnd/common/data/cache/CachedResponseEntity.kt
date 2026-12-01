package com.bernardo.whitelabel.sample.dnd.common.data.cache

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One cached API response: the raw JSON [body] of the request identified by [cacheKey]
 * (`/monsters?name=gob`), and when it was fetched. Added in database version 2.
 */
@Entity(tableName = "cached_responses")
internal data class CachedResponseEntity(
    @PrimaryKey val cacheKey: String,
    val body: String,
    /** Epoch milliseconds. */
    val fetchedAt: Long,
)
