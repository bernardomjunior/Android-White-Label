package com.bernardo.whitelabel.sample.dnd.reference.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One reference entry, identified by its [kind] and API [index]. */
class ReferenceDetailViewModel(
    private val kind: ReferenceKind,
    private val index: String,
    private val repository: ReferenceRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<ReferenceDetailUiState>(ReferenceDetailUiState.Loading)
    val state: StateFlow<ReferenceDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null

    init {
        load()
    }

    fun onAction(action: ReferenceDetailAction) {
        when (action) {
            ReferenceDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = ReferenceDetailUiState.Loading
            _state.value = when (val result = repository.document(kind, index)) {
                is DataResult.Success -> ReferenceDetailUiState.Content(result.value)
                is DataResult.Failure -> ReferenceDetailUiState.Error(result.error)
            }
        }
    }
}
