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
internal const val SEARCH_DEBOUNCE_MILLIS = 300L

/** Monster list: search by name (debounced), filter by challenge rating, mark favorites. */
class BestiaryViewModel(
    private val repository: MonsterRepository,
    private val favorites: FavoriteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BestiaryUiState())
    val state: StateFlow<BestiaryUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val challengeRating = MutableStateFlow<Double?>(null)
    private val retries = MutableStateFlow(0)

    init {
        viewModelScope.launch { loadOnChanges() }
        viewModelScope.launch {
            favorites.observeIndexes(FavoriteKind.Monster).collect { indexes ->
                _state.update { it.copy(favorites = indexes) }
            }
        }
    }

    fun onAction(action: BestiaryAction) {
        when (action) {
            is BestiaryAction.QueryChanged -> {
                _state.update { it.copy(query = action.query) }
                query.value = action.query
            }
            is BestiaryAction.ChallengeRatingSelected -> {
                _state.update { it.copy(challengeRating = action.challengeRating) }
                challengeRating.value = action.challengeRating
            }
            is BestiaryAction.ToggleFavorite -> {
                val monster = action.monster
                val isFavorite = monster.index in _state.value.favorites
                viewModelScope.launch {
                    favorites.toggle(Favorite(FavoriteKind.Monster, monster.index, monster.name), isFavorite)
                }
            }
            BestiaryAction.Retry -> retries.update { it + 1 }
        }
    }

    @OptIn(FlowPreview::class)
    private suspend fun loadOnChanges() {
        // Clearing the search applies at once; typing waits for a pause.
        val debouncedQuery = query.debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        combine(debouncedQuery, challengeRating, retries) { text, rating, _ -> text to rating }
            .collectLatest { (text, rating) ->
                _state.update { it.copy(list = MonsterListState.Loading) }
                val list = when (val result = repository.monsters(text, rating)) {
                    is DataResult.Success ->
                        if (result.value.isEmpty()) MonsterListState.Empty else MonsterListState.Content(result.value)
                    is DataResult.Failure -> MonsterListState.Error(result.error)
                }
                _state.update { it.copy(list = list) }
            }
    }
}
