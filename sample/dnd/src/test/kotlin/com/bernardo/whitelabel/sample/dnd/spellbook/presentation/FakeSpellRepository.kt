package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary

/** The arguments of one `spells` call. */
internal data class SpellQuery(val query: String, val level: Int?, val school: SpellSchool?)

/** Records calls and answers with the next queued result (or the last one, once the queue is down to it). */
internal class FakeSpellRepository(
    listResults: List<DataResult<List<SpellSummary>, DataError>> = listOf(DataResult.Success(PreviewSpells.summaries)),
    detailResults: List<DataResult<Spell, DataError>> = listOf(DataResult.Success(PreviewSpells.fireball)),
) : SpellRepository {

    val listCalls = mutableListOf<SpellQuery>()
    val detailCalls = mutableListOf<String>()

    private val listQueue = ArrayDeque(listResults)
    private val detailQueue = ArrayDeque(detailResults)

    override suspend fun spells(query: String, level: Int?, school: SpellSchool?): DataResult<List<SpellSummary>, DataError> {
        listCalls += SpellQuery(query, level, school)
        return if (listQueue.size > 1) listQueue.removeFirst() else listQueue.first()
    }

    override suspend fun spell(index: String): DataResult<Spell, DataError> {
        detailCalls += index
        return if (detailQueue.size > 1) detailQueue.removeFirst() else detailQueue.first()
    }
}
