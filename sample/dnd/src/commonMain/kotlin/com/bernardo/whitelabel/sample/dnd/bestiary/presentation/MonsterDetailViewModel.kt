package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.observeIndexes
import com.bernardo.whitelabel.sample.dnd.common.domain.toggle
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Stat block of one monster, identified by its API [index]. */
class MonsterDetailViewModel(
    private val index: String,
    private val repository: MonsterRepository,
    private val favorites: FavoriteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<MonsterDetailUiState>(MonsterDetailUiState.Loading)
    val state: StateFlow<MonsterDetailUiState> = _state.asStateFlow()

    private var loading: Job? = null
    private var isFavorite = false

    init {
        load()
        viewModelScope.launch {
            favorites.observeIndexes(FavoriteKind.Monster).collect { indexes ->
                isFavorite = index in indexes
                _state.update { current ->
                    if (current is MonsterDetailUiState.Content) current.copy(isFavorite = isFavorite) else current
                }
            }
        }
    }

    fun onAction(action: MonsterDetailAction) {
        when (action) {
            MonsterDetailAction.ToggleFavorite -> {
                val monster = (_state.value as? MonsterDetailUiState.Content)?.monster ?: return
                viewModelScope.launch {
                    favorites.toggle(Favorite(FavoriteKind.Monster, monster.index, monster.name), isFavorite)
                }
            }
            MonsterDetailAction.Retry -> load()
        }
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            _state.value = MonsterDetailUiState.Loading
            _state.value = when (val result = repository.monster(index)) {
                is DataResult.Success -> MonsterDetailUiState.Content(result.value, isFavorite)
                is DataResult.Failure -> MonsterDetailUiState.Error(result.error)
            }
        }
    }
}
