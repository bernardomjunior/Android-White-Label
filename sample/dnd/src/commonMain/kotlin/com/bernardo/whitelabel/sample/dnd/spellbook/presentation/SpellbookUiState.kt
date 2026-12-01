package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary

/** Everything the spell list screen shows. */
data class SpellbookUiState(
    val query: String = "",
    val level: Int? = null,
    val school: SpellSchool? = null,
    val list: SpellListState = SpellListState.Loading,
)

sealed interface SpellListState {
    data object Loading : SpellListState
    data class Content(val spells: List<SpellSummary>) : SpellListState
    data object Empty : SpellListState
    data class Error(val error: DataError) : SpellListState
}

sealed interface SpellbookAction {
    data class QueryChanged(val query: String) : SpellbookAction
    data class LevelSelected(val level: Int?) : SpellbookAction
    data class SchoolSelected(val school: SpellSchool?) : SpellbookAction
    data object Retry : SpellbookAction
}

sealed interface SpellDetailUiState {
    data object Loading : SpellDetailUiState
    data class Content(val spell: Spell) : SpellDetailUiState
    data class Error(val error: DataError) : SpellDetailUiState
}

sealed interface SpellDetailAction {
    data object Retry : SpellDetailAction
}
