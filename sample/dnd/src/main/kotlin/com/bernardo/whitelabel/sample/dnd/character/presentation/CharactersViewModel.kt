package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** The saved characters, newest first. */
class CharactersViewModel(repository: CharacterRepository) : ViewModel() {

    val state: StateFlow<CharactersUiState> = repository.observeAll()
        .map { characters -> if (characters.isEmpty()) CharactersUiState.Empty else CharactersUiState.Content(characters) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, CharactersUiState.Loading)
}

/** One saved character. Deleting it turns the state to [CharacterSheetUiState.Missing]. */
class CharacterSheetViewModel(
    private val id: Long,
    private val repository: CharacterRepository,
) : ViewModel() {

    val state: StateFlow<CharacterSheetUiState> = repository.observe(id)
        .map { character -> character?.let { CharacterSheetUiState.Content(it) } ?: CharacterSheetUiState.Missing }
        .stateIn(viewModelScope, SharingStarted.Eagerly, CharacterSheetUiState.Loading)

    fun onAction(action: CharacterSheetAction) {
        when (action) {
            CharacterSheetAction.Delete -> viewModelScope.launch { repository.delete(id) }
        }
    }
}
