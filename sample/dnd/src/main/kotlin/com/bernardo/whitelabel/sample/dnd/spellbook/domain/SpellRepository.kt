package com.bernardo.whitelabel.sample.dnd.spellbook.domain

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

interface SpellRepository {

    /** Spells whose name contains [query] (blank for all), optionally of one [level] and [school]. */
    suspend fun spells(query: String, level: Int?, school: SpellSchool?): DataResult<List<SpellSummary>, DataError>

    suspend fun spell(index: String): DataResult<Spell, DataError>
}
