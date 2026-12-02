package com.bernardo.whitelabel.sample.dnd.reference.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Browses one reference kind at a time. The whole list of a kind is loaded once (it is cached) and
 * the search runs on the device, so typing makes no requests.
 */
class ReferenceViewModel(
    private val repository: ReferenceRepository,
) : ViewModel() {

    private val kind = MutableStateFlow(ReferenceKind.Classes)
    private val query = MutableStateFlow("")
    private val searchOpen = MutableStateFlow(false)
    private val retries = MutableStateFlow(0)
    private val loaded = MutableStateFlow<Loaded>(Loaded.Loading)

    val state: StateFlow<ReferenceUiState> = combine(kind, query, searchOpen, loaded) { selectedKind, text, open, load ->
        ReferenceUiState(kind = selectedKind, query = text, isSearchOpen = open, list = load.toListState(text))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ReferenceUiState())

    init {
        viewModelScope.launch {
            combine(kind, retries) { selectedKind, _ -> selectedKind }.collectLatest { selectedKind ->
                loaded.value = Loaded.Loading
                loaded.value = when (val result = repository.entries(selectedKind)) {
                    is DataResult.Success -> Loaded.Ready(result.value)
                    is DataResult.Failure -> Loaded.Failed(result.error)
                }
            }
        }
    }

    fun onAction(action: ReferenceAction) {
        when (action) {
            is ReferenceAction.KindSelected -> {
                if (action.kind == kind.value) return
                // Clear the old kind's entries first, so they are never shown under the new kind.
                loaded.value = Loaded.Loading
                kind.value = action.kind
            }
            is ReferenceAction.QueryChanged -> query.value = action.query
            ReferenceAction.SearchOpened -> searchOpen.value = true
            ReferenceAction.SearchClosed -> {
                searchOpen.value = false
                query.value = ""
            }
            ReferenceAction.Retry -> retries.update { it + 1 }
        }
    }

    private sealed interface Loaded {
        data object Loading : Loaded
        data class Ready(val entries: List<ReferenceEntry>) : Loaded
        data class Failed(val error: DataError) : Loaded

        fun toListState(query: String): ReferenceListState = when (this) {
            Loading -> ReferenceListState.Loading
            is Failed -> ReferenceListState.Error(error)
            is Ready -> {
                val matches = entries.filter { it.name.contains(query.trim(), ignoreCase = true) }
                if (matches.isEmpty()) ReferenceListState.Empty else ReferenceListState.Content(matches)
            }
        }
    }
}
