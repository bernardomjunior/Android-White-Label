package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** The saved monsters and spells, newest first within each group. */
class FavoritesViewModel(
    private val favorites: FavoriteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val state: StateFlow<FavoritesUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            favorites.observeAll().collect { all ->
                _state.value = if (all.isEmpty()) {
                    FavoritesUiState.Empty
                } else {
                    FavoritesUiState.Content(
                        monsters = all.filter { it.kind == FavoriteKind.Monster },
                        spells = all.filter { it.kind == FavoriteKind.Spell },
                    )
                }
            }
        }
    }

    fun onAction(action: FavoritesAction) {
        when (action) {
            is FavoritesAction.Remove -> viewModelScope.launch {
                favorites.remove(action.favorite.kind, action.favorite.index)
            }
        }
    }
}
