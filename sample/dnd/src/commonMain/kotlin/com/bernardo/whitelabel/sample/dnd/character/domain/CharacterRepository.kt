package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.flow.Flow

/** Characters saved on the device. */
interface CharacterRepository {
    /** All characters, newest first. */
    fun observeAll(): Flow<List<Character>>

    /** One character, or null when it does not exist (or was deleted). */
    fun observe(id: Long): Flow<Character?>

    /** Saves a new character and returns its id. */
    suspend fun save(character: Character): Long

    suspend fun delete(id: Long)
}

/** The races, classes and backgrounds a character can be built from (from the API, cached). */
interface CharacterOptionsRepository {
    suspend fun races(): DataResult<List<CharacterOption>, DataError>
    suspend fun classes(): DataResult<List<CharacterOption>, DataError>
    suspend fun backgrounds(): DataResult<List<CharacterOption>, DataError>
    suspend fun race(index: String): DataResult<RaceOption, DataError>
    suspend fun characterClass(index: String): DataResult<ClassOption, DataError>
    suspend fun background(index: String): DataResult<BackgroundOption, DataError>
}
