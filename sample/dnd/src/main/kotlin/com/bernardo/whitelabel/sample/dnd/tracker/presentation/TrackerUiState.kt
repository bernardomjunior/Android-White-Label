package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntry
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combat
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition

/** Everything the combat tracker shows. */
data class TrackerUiState(
    /** False until the saved fight is read. */
    val isLoaded: Boolean = false,
    val combat: Combat = Combat(),
    /** Saved characters that can be added to the fight. */
    val characters: List<Character> = emptyList(),
    /** Names of the monsters whose stat block is still loading. */
    val loading: List<String> = emptyList(),
    /** Why the last monster could not be added, until it is dismissed. */
    val error: DataError? = null,
)

sealed interface TrackerAction {
    /** Adds every copy of every monster of an encounter. */
    data class AddEncounter(val entries: List<EncounterEntry>) : TrackerAction

    /** Adds one copy of a bestiary monster. */
    data class AddMonster(val index: String, val name: String) : TrackerAction
    data class AddCharacter(val characterId: Long) : TrackerAction
    data class SetInitiative(val id: Int, val initiative: Int?) : TrackerAction
    data class Damage(val id: Int, val amount: Int) : TrackerAction
    data class Heal(val id: Int, val amount: Int) : TrackerAction
    data class ToggleCondition(val id: Int, val condition: CombatCondition) : TrackerAction
    data class Remove(val id: Int) : TrackerAction

    /** Rolls `d20 + Dexterity modifier` for everyone without an initiative. */
    data object RollInitiatives : TrackerAction
    data object Start : TrackerAction
    data object NextTurn : TrackerAction
    data object End : TrackerAction
    data object Clear : TrackerAction
    data object DismissError : TrackerAction
}
