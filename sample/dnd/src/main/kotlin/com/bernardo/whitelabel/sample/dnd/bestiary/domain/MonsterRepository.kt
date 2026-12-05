package com.bernardo.whitelabel.sample.dnd.bestiary.domain

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

interface MonsterRepository {

    /** Monsters whose name contains [query] (blank for all), optionally with one [challengeRating]. */
    suspend fun monsters(query: String, challengeRating: Double?): DataResult<List<MonsterSummary>, DataError>

    suspend fun monster(index: String): DataResult<Monster, DataError>
}
