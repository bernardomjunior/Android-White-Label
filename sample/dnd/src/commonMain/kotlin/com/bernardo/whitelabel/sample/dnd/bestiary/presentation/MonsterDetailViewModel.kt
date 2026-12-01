package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Stat block of one monster, identified by its API [index]. */
class MonsterDetailViewModel(
    private val index: String,
    private val repository: MonsterRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<MonsterDetailUiState>(MonsterDetailUiState.Loading)
    val state: StateFlow<MonsterDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null

    init {
        load()
    }

    fun onAction(action: MonsterDetailAction) {
        when (action) {
            MonsterDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = MonsterDetailUiState.Loading
            _state.value = when (val result = repository.monster(index)) {
                is DataResult.Success -> MonsterDetailUiState.Content(result.value)
                is DataResult.Failure -> MonsterDetailUiState.Error(result.error)
            }
        }
    }
}
