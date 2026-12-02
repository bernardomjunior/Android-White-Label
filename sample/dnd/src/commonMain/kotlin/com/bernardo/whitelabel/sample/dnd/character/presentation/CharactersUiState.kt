package com.bernardo.whitelabel.sample.dnd.character.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.Character

/** The saved characters list. */
sealed interface CharactersUiState {
    data object Loading : CharactersUiState
    data object Empty : CharactersUiState
    data class Content(val characters: List<Character>) : CharactersUiState
}

/** One character's sheet. */
sealed interface CharacterSheetUiState {
    data object Loading : CharacterSheetUiState

    /** The character does not exist (it was deleted). */
    data object Missing : CharacterSheetUiState
    data class Content(val character: Character) : CharacterSheetUiState
}

sealed interface CharacterSheetAction {
    data object Delete : CharacterSheetAction
}

/** Detail-pane keys of the characters destination. */
internal object CharacterKeys {
    private const val NEW = "new/"
    private const val SAVED = "character/"

    /** A builder session; [session] makes each "new character" a fresh builder. */
    fun builder(session: Int): String = "$NEW$session"

    fun character(id: Long): String = "$SAVED$id"

    fun isBuilder(key: String): Boolean = key.startsWith(NEW)

    /** The character id in a saved-character key, or null. */
    fun characterId(key: String): Long? = key.removePrefix(SAVED).takeIf { key.startsWith(SAVED) }?.toLongOrNull()
}
