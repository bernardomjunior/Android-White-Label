package com.bernardo.whitelabel.sample.dnd.encounter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterRepository
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterEntry
import com.bernardo.whitelabel.sample.dnd.encounter.domain.EncounterRules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The most copies of one monster in an encounter. */
internal const val MAX_COPIES = 20

/**
 * The encounter being planned: the party and the monsters. Monsters come from the bestiary, whose
 * detail (cached, so usually instant) gives the XP. The plan lives as long as the ViewModel; it is
 * not saved.
 */
class EncounterViewModel(
    private val monsters: MonsterRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EncounterUiState())
    val state: StateFlow<EncounterUiState> = _state.asStateFlow()

    fun onAction(action: EncounterAction) {
        when (action) {
            is EncounterAction.SetPartySize -> _state.update {
                it.copy(party = it.party.copy(size = action.size.coerceIn(EncounterRules.MIN_PARTY_SIZE, EncounterRules.MAX_PARTY_SIZE)))
            }
            is EncounterAction.SetPartyLevel -> _state.update {
                it.copy(party = it.party.copy(level = action.level.coerceIn(EncounterRules.MIN_LEVEL, EncounterRules.MAX_LEVEL)))
            }
            is EncounterAction.AddMonster -> add(action.index, action.name)
            is EncounterAction.ChangeCount -> _state.update { it.copy(entries = it.entries.changeCount(action.index, action.delta)) }
            is EncounterAction.Remove -> _state.update { state -> state.copy(entries = state.entries.filterNot { it.index == action.index }) }
            EncounterAction.Clear -> _state.update { it.copy(entries = emptyList(), error = null) }
            is EncounterAction.SetRecommendation -> _state.update { it.copy(recommendFor = action.difficulty) }
            EncounterAction.DismissError -> _state.update { it.copy(error = null) }
        }
    }

    private fun add(index: String, name: String) {
        val known = _state.value.entries.any { it.index == index }
        if (known) {
            _state.update { it.copy(entries = it.entries.changeCount(index, +1)) }
            return
        }
        _state.update { it.copy(loading = it.loading + name, error = null) }
        viewModelScope.launch {
            val result = monsters.monster(index)
            _state.update { state ->
                val withoutLoading = state.copy(loading = state.loading - name)
                when (result) {
                    is DataResult.Success -> {
                        val monster = result.value
                        val entry = EncounterEntry(monster.index, monster.name, monster.challengeRating, monster.xp, count = 1)
                        // The same monster may have been added again while this one loaded.
                        val entries = if (withoutLoading.entries.any { it.index == index }) {
                            withoutLoading.entries.changeCount(index, +1)
                        } else {
                            withoutLoading.entries + entry
                        }
                        withoutLoading.copy(entries = entries)
                    }
                    is DataResult.Failure -> withoutLoading.copy(error = result.error)
                }
            }
        }
    }

    private fun List<EncounterEntry>.changeCount(index: String, delta: Int): List<EncounterEntry> =
        mapNotNull { entry ->
            if (entry.index != index) {
                entry
            } else {
                val count = (entry.count + delta).coerceAtMost(MAX_COPIES)
                if (count <= 0) null else entry.copy(count = count)
            }
        }
}
