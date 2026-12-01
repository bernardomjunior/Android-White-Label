package com.bernardo.whitelabel.sample.dnd.common.data.cache

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
internal interface CachedResponseDao {

    @Query("SELECT * FROM cached_responses WHERE cacheKey = :cacheKey")
    suspend fun get(cacheKey: String): CachedResponseEntity?

    @Upsert
    suspend fun put(entity: CachedResponseEntity)

    @Query("DELETE FROM cached_responses")
    suspend fun clear()
}
