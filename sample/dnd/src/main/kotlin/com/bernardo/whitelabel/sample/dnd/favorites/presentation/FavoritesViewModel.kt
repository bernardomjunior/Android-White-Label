package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** How many monster pictures are looked up at the same time. */
private const val MAX_PARALLEL_IMAGES = 4

/** The saved monsters and spells, newest first within each group. */
class FavoritesViewModel(
    private val favorites: FavoriteRepository,
    private val monsters: MonsterRepository,
) : ViewModel() {

    private val _state = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val state: StateFlow<FavoritesUiState> = _state.asStateFlow()

    private val images = mutableMapOf<String, String>()
    private val requestedImages = mutableSetOf<String>()
    private val imagePermits = Semaphore(MAX_PARALLEL_IMAGES)

    init {
        viewModelScope.launch {
            favorites.observeAll().collect { all ->
                _state.value = if (all.isEmpty()) {
                    FavoritesUiState.Empty
                } else {
                    FavoritesUiState.Content(
                        monsters = all.filter { it.kind == FavoriteKind.Monster },
                        spells = all.filter { it.kind == FavoriteKind.Spell },
                        monsterImages = images.toMap(),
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
            is FavoritesAction.MonsterShown -> loadImage(action.index)
        }
    }

    /** A favorite only stores its name, so the picture comes from the (cached) monster detail. */
    private fun loadImage(index: String) {
        if (!requestedImages.add(index)) return
        viewModelScope.launch {
            imagePermits.withPermit {
                when (val result = monsters.monster(index)) {
                    is DataResult.Success -> result.value.imageUrl?.let { url ->
                        images[index] = url
                        _state.update { current ->
                            if (current is FavoritesUiState.Content) {
                                current.copy(monsterImages = images.toMap())
                            } else {
                                current
                            }
                        }
                    }
                    // Allow another try the next time the row is shown.
                    is DataResult.Failure -> requestedImages.remove(index)
                }
            }
        }
    }
}
