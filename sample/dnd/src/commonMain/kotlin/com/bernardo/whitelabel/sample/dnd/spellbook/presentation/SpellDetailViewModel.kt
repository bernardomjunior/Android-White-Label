package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Description of one spell, identified by its API [index]. */
class SpellDetailViewModel(
    private val index: String,
    private val repository: SpellRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<SpellDetailUiState>(SpellDetailUiState.Loading)
    val state: StateFlow<SpellDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null

    init {
        load()
    }

    fun onAction(action: SpellDetailAction) {
        when (action) {
            SpellDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = SpellDetailUiState.Loading
            _state.value = when (val result = repository.spell(index)) {
                is DataResult.Success -> SpellDetailUiState.Content(result.value)
                is DataResult.Failure -> SpellDetailUiState.Error(result.error)
            }
        }
    }
}
