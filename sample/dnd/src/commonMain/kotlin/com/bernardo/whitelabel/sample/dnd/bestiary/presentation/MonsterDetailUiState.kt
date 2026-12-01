package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError

sealed interface MonsterDetailUiState {
    data object Loading : MonsterDetailUiState
    data class Content(val monster: Monster) : MonsterDetailUiState
    data class Error(val error: DataError) : MonsterDetailUiState
}

sealed interface MonsterDetailAction {
    data object Retry : MonsterDetailAction
}
