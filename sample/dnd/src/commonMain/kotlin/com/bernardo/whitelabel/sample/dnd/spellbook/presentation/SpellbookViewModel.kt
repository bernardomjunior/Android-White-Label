package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Typing pauses this long before a search request is sent. */
internal const val SPELL_SEARCH_DEBOUNCE_MILLIS = 300L

/** Spell list: search by name (debounced), filter by level and school. */
class SpellbookViewModel(
    private val repository: SpellRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SpellbookUiState())
    val state: StateFlow<SpellbookUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val level = MutableStateFlow<Int?>(null)
    private val school = MutableStateFlow<SpellSchool?>(null)
    private val retries = MutableStateFlow(0)

    init {
        viewModelScope.launch { loadOnChanges() }
    }

    fun onAction(action: SpellbookAction) {
        when (action) {
            is SpellbookAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                query.value = action.query
            }
            is SpellbookAction.LevelSelected -> {
                _state.update { it.copy(level = action.level) }
                level.value = action.level
            }
            is SpellbookAction.SchoolSelected -> {
                _state.update { it.copy(school = action.school) }
                school.value = action.school
            }
            SpellbookAction.Retry -> retries.update { it + 1 }
        }
    }

    @OptIn(FlowPreview::class)
    private suspend fun loadOnChanges() {
        // Clearing the search applies at once; typing waits for a pause.
        val debouncedQuery = query.debounce { if (it.isBlank()) 0L else SPELL_SEARCH_DEBOUNCE_MILLIS }
        combine(debouncedQuery, level, school, retries) { text, lvl, sch, _ -> Triple(text, lvl, sch) }
            .collectLatest { (text, lvl, sch) ->
                _state.update { it.copy(list = SpellListState.Loading) }
                val list = when (val result = repository.spells(text, lvl, sch)) {
                    is DataResult.Success ->
                        if (result.value.isEmpty()) SpellListState.Empty else SpellListState.Content(result.value)
                    is DataResult.Failure -> SpellListState.Error(result.error)
                }
                _state.update { it.copy(list = list) }
            }
    }
}
