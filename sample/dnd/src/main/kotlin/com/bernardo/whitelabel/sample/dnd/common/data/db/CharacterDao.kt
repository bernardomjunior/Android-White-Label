package com.bernardo.whitelabel.sample.dnd.common.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CharacterDao {

    @Query("SELECT * FROM characters ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :id")
    fun observe(id: Long): Flow<CharacterEntity?>

    @Insert
    suspend fun insert(entity: CharacterEntity): Long

    @Query("DELETE FROM characters WHERE id = :id")
    suspend fun delete(id: Long)
}
