package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.core.common.result.map
import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.common.data.SrdApi
import com.bernardo.whitelabel.sample.dnd.common.data.get
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary

internal class SpellRepositoryImpl(private val api: SrdApi) : SpellRepository {

    override suspend fun spells(
        query: String,
        level: Int?,
        school: SpellSchool?,
    ): DataResult<List<SpellSummary>, DataError> {
        val params = buildMap {
            if (query.isNotBlank()) put("name", query.trim())
            if (level != null) put("level", level.toString())
            if (school != null) put("school", school.index)
        }
        return api.get<ResourceListDto>("/spells", params).map { it.toSpellSummaries() }
    }

    override suspend fun spell(index: String): DataResult<Spell, DataError> =
        api.get<SpellDto>("/spells/$index").map { it.toSpell() }
}
