package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.toBrief
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.observeIndexes
import com.bernardo.whitelabel.sample.dnd.common.domain.toggle
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** Typing pauses this long before a search request is sent. */
internal const val SEARCH_DEBOUNCE_MILLIS = 300L

/** How many row details load at the same time. */
internal const val MAX_PARALLEL_BRIEFS = 4

/** Monster list: search by name (debounced), filter by challenge rating, mark favorites. */
class BestiaryViewModel(
    private val repository: MonsterRepository,
    private val favorites: FavoriteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BestiaryUiState())
    val state: StateFlow<BestiaryUiState> = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val challengeRating = MutableStateFlow<Double?>(null)
    private val onlyRatings = MutableStateFlow<List<Double>?>(null)
    private val retries = MutableStateFlow(0)
    private val requestedBriefs = mutableSetOf<String>()
    private val briefPermits = Semaphore(MAX_PARALLEL_BRIEFS)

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
            is BestiaryAction.OnlyChallengeRatings -> onlyRatings.value = action.ratings
            is BestiaryAction.ToggleFavorite -> {
                val monster = action.monster
                val isFavorite = monster.index in _state.value.favorites
                viewModelScope.launch {
                    favorites.toggle(Favorite(FavoriteKind.Monster, monster.index, monster.name), isFavorite)
                }
            }
            is BestiaryAction.RowShown -> loadBrief(action.index)
            BestiaryAction.Retry -> retries.update { it + 1 }
        }
    }

    /**
     * The list only has names, so each row's type, challenge rating and picture come from its
     * detail. The detail is cached, so opening the monster later is instant (and works offline).
     * At most [MAX_PARALLEL_BRIEFS] details load at once, so a fast scroll does not flood the API.
     */
    private fun loadBrief(index: String) {
        if (!requestedBriefs.add(index)) return
        viewModelScope.launch {
            briefPermits.withPermit {
                when (val result = repository.monster(index)) {
                    is DataResult.Success ->
                        _state.update { it.copy(briefs = it.briefs + (index to result.value.toBrief())) }
                    // Allow another try the next time the row is shown.
                    is DataResult.Failure -> requestedBriefs.remove(index)
                }
            }
        }
    }

    private data class Request(val text: String, val rating: Double?, val only: List<Double>?, val retry: Int)

    /**
     * The monsters of any of [ratings] whose name contains [text], by name. The API filters one
     * rating per request, so each rating is its own request (at most [MAX_PARALLEL_BRIEFS] at once).
     */
    private suspend fun monstersOfRatings(
        text: String,
        ratings: List<Double>,
    ): DataResult<List<MonsterSummary>, DataError> {
        val found = mutableListOf<MonsterSummary>()
        for (group in ratings.chunked(MAX_PARALLEL_BRIEFS)) {
            val results = coroutineScope { group.map { async { repository.monsters(text, it) } }.awaitAll() }
            for (result in results) {
                when (result) {
                    is DataResult.Success -> found += result.value
                    is DataResult.Failure -> return result
                }
            }
        }
        return DataResult.Success(found.distinctBy { it.index }.sortedBy { it.name })
    }

    @OptIn(FlowPreview::class)
    private suspend fun loadOnChanges() {
        // Clearing the search applies at once; typing waits for a pause.
        val debouncedQuery = query.debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MILLIS }
        combine(debouncedQuery, challengeRating, onlyRatings, retries) { text, rating, only, retry -> Request(text, rating, only, retry) }
            .collectLatest { (text, rating, only) ->
                _state.update { it.copy(list = MonsterListState.Loading) }
                val result = if (only == null) repository.monsters(text, rating) else monstersOfRatings(text, only)
                val list = when (result) {
                    is DataResult.Success ->
                        if (result.value.isEmpty()) MonsterListState.Empty else MonsterListState.Content(result.value)
                    is DataResult.Failure -> MonsterListState.Error(result.error)
                }
                _state.update { it.copy(list = list) }
            }
    }
}
