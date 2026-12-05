package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOption
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOption
import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.get
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Reads builder options through [SrdApi], so they are cached and work offline once loaded. */
internal class CharacterOptionsRepositoryImpl(private val api: SrdApi) : CharacterOptionsRepository {

    override suspend fun races(): DataResult<List<CharacterOption>, DataError> =
        api.get<ResourceListDto>("/races").map { it.toOptions() }

    override suspend fun classes(): DataResult<List<CharacterOption>, DataError> =
        api.get<ResourceListDto>("/classes").map { it.toOptions() }

    override suspend fun backgrounds(): DataResult<List<CharacterOption>, DataError> =
        api.get<ResourceListDto>("/backgrounds").map { it.toOptions() }

    override suspend fun race(index: String): DataResult<RaceOption, DataError> =
        api.get<BuilderRaceDto>("/races/$index").map { it.toRaceOption() }

    override suspend fun characterClass(index: String): DataResult<ClassOption, DataError> =
        api.get<BuilderClassDto>("/classes/$index").map { it.toClassOption() }

    override suspend fun background(index: String): DataResult<BackgroundOption, DataError> =
        api.get<BuilderBackgroundDto>("/backgrounds/$index").map { it.toBackgroundOption() }
}
