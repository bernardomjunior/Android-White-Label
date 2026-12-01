package com.bernardo.whitelabel.sample.dnd.bestiary.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.get
import com.bernardo.whitelabel.sample.dnd.common.data.toQueryValue
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

internal class MonsterRepositoryImpl(private val api: SrdApi) : MonsterRepository {

    override suspend fun monsters(
        query: String,
        challengeRating: Double?,
    ): DataResult<List<MonsterSummary>, DataError> {
        val params = buildMap {
            if (query.isNotBlank()) put("name", query.trim())
            if (challengeRating != null) put("challenge_rating", challengeRating.toQueryValue())
        }
        return api.get<ResourceListDto>("/monsters", params).map { it.toMonsterSummaries() }
    }

    override suspend fun monster(index: String): DataResult<Monster, DataError> =
        api.get<MonsterDto>("/monsters/$index").map { it.toMonster(origin = api.origin) }
}
