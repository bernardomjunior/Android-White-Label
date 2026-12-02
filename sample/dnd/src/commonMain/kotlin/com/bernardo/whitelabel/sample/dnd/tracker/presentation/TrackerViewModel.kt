package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combat
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combatant
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import com.bernardo.whitelabel.sample.dnd.tracker.domain.numberedNames
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * The fight in progress. It is read from the device when the ViewModel starts and saved after every
 * change, so it survives closing the app. Monsters come from the bestiary (their detail, cached,
 * gives hit points, Dexterity and armor class) and characters from the saved characters.
 *
 * @param rollD20 gives a die roll from 1 to 20 (replaceable in tests).
 */
class TrackerViewModel(
    private val repository: CombatRepository,
    private val monsters: MonsterRepository,
    private val characters: CharacterRepository,
    private val rollD20: () -> Int = { Random.nextInt(1, 21) },
) : ViewModel() {

    private val _state = MutableStateFlow(TrackerUiState())
    val state: StateFlow<TrackerUiState> = _state.asStateFlow()

    /** Completes once the saved fight is read; changes wait for it so they never act on the empty start state. */
    private val loaded = CompletableDeferred<Unit>()

    init {
        viewModelScope.launch {
            val saved = repository.load()
            _state.update { it.copy(combat = saved, isLoaded = true) }
            loaded.complete(Unit)
        }
        viewModelScope.launch {
            characters.observeAll().collect { list -> _state.update { it.copy(characters = list) } }
        }
    }

    fun onAction(action: TrackerAction) {
        when (action) {
            is TrackerAction.AddEncounter -> action.entries.forEach { addMonster(it.index, it.name, it.count) }
            is TrackerAction.AddMonster -> addMonster(action.index, action.name, count = 1)
            is TrackerAction.AddCharacter -> addCharacter(action.characterId)
            is TrackerAction.SetInitiative -> mutate { it.setInitiative(action.id, action.initiative) }
            is TrackerAction.Damage -> mutate { it.damage(action.id, action.amount) }
            is TrackerAction.Heal -> mutate { it.heal(action.id, action.amount) }
            is TrackerAction.ToggleCondition -> mutate { it.toggleCondition(action.id, action.condition) }
            is TrackerAction.Remove -> mutate { it.remove(action.id) }
            TrackerAction.RollInitiatives -> mutate { it.rollMissingInitiatives(rollD20) }
            // Starting rolls for whoever has no initiative yet, so the order is complete.
            TrackerAction.Start -> mutate { it.rollMissingInitiatives(rollD20).start() }
            TrackerAction.NextTurn -> mutate { it.nextTurn() }
            TrackerAction.End -> mutate { it.end() }
            TrackerAction.Clear -> mutate { it.clear() }
            TrackerAction.DismissError -> _state.update { it.copy(error = null) }
        }
    }

    private fun addMonster(index: String, name: String, count: Int) {
        _state.update { it.copy(loading = it.loading + name, error = null) }
        viewModelScope.launch {
            val result = monsters.monster(index)
            _state.update { it.copy(loading = it.loading - name) }
            when (result) {
                is DataResult.Success -> mutate { combat -> combat.addCopies(result.value, count) }
                is DataResult.Failure -> _state.update { it.copy(error = result.error) }
            }
        }
    }

    private fun addCharacter(id: Long) {
        val character = _state.value.characters.firstOrNull { it.id == id } ?: return
        mutate { combat ->
            val name = numberedNames(character.name, combat.combatants.map { it.name }, 1).single()
            combat.add(
                Combatant(
                    id = 0,
                    name = name,
                    kind = CombatantKind.Character,
                    maxHitPoints = character.maxHitPoints,
                    hitPoints = character.maxHitPoints,
                    initiative = null,
                    dexModifier = character.modifier(Ability.Dexterity),
                    armorClass = character.armorClass,
                ),
            )
        }
    }

    private fun Combat.addCopies(monster: Monster, count: Int): Combat {
        var result = this
        numberedNames(monster.name, combatants.map { it.name }, count).forEach { name ->
            result = result.add(
                Combatant(
                    id = 0,
                    name = name,
                    kind = CombatantKind.Monster,
                    maxHitPoints = monster.hitPoints.coerceAtLeast(1),
                    hitPoints = monster.hitPoints,
                    initiative = null,
                    dexModifier = abilityModifier(monster.abilityScores.dexterity),
                    armorClass = monster.armorClass,
                ),
            )
        }
        return result
    }

    /** Applies [change] to the fight once it is loaded, shows the result and saves it. */
    private fun mutate(change: (Combat) -> Combat) {
        viewModelScope.launch {
            loaded.await()
            val updated = change(_state.value.combat)
            _state.update { it.copy(combat = updated) }
            repository.save(updated)
        }
    }
}
