package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

/** Everything the monster list screen shows. */
data class BestiaryUiState(
    val query: String = "",
    val challengeRating: Double? = null,
    val list: MonsterListState = MonsterListState.Loading,
    /** API indexes of the monsters saved as favorites. */
    val favorites: Set<String> = emptySet(),
)

sealed interface MonsterListState {
    data object Loading : MonsterListState
    data class Content(val monsters: List<MonsterSummary>) : MonsterListState
    data object Empty : MonsterListState
    data class Error(val error: DataError) : MonsterListState
}

sealed interface BestiaryAction {
    data class QueryChanged(val query: String) : BestiaryAction
    data class ChallengeRatingSelected(val challengeRating: Double?) : BestiaryAction
    data class ToggleFavorite(val monster: MonsterSummary) : BestiaryAction
    data object Retry : BestiaryAction
}
