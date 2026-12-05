package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOptionsRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterRepository
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.SkillRules
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** At most this many option details are requested at the same time. */
private const val MAX_PARALLEL_DETAILS = 4

/** How long a picked row stays highlighted before the builder moves to the next step. */
private const val PICK_FEEDBACK_MILLIS = 300L

/**
 * Moves to the step after [step] if the builder is on [step] and it is complete (a pick whose
 * details are in). Otherwise unchanged, so a pick made from another step does not jump around.
 */
private fun CharacterBuilderUiState.advancedFrom(step: BuilderStep): CharacterBuilderUiState =
    if (this.step == step && isComplete(step)) copy(step = BuilderStep.entries[step.ordinal + 1]) else this

/**
 * The multi-step character builder. Option lists load at start, and as soon as a list is in, the
 * details of every option in it load too (bonuses, hit die, skill choices), so each row can show
 * them and picking is instant. Picking a race, class or background moves to the next step; any
 * step can be opened from the step list once the steps before it are complete. Every rule lives in
 * the domain (`AbilityScoreRules`, `SkillRules`); this class only keeps the choices and the step.
 */
class CharacterBuilderViewModel(
    private val options: CharacterOptionsRepository,
    private val characters: CharacterRepository,
) : ViewModel() {

    private val mutableState = MutableStateFlow(CharacterBuilderUiState())
    val state: StateFlow<CharacterBuilderUiState> = mutableState.asStateFlow()

    private val detailLimit = Semaphore(MAX_PARALLEL_DETAILS)

    private var advanceJob: Job? = null

    // When the picked option's details arrive after the pick, the builder moves on then.
    private val raceDetails = DetailLoader(
        step = BuilderStep.Race,
        selected = { it.selectedRace },
        read = { it.raceDetails },
        write = { copy(raceDetails = it) },
        fetch = options::race,
    )
    private val classDetails = DetailLoader(
        step = BuilderStep.Class,
        selected = { it.selectedClass },
        read = { it.classDetails },
        write = { copy(classDetails = it) },
        fetch = options::characterClass,
    )
    private val backgroundDetails = DetailLoader(
        step = BuilderStep.Background,
        selected = { it.selectedBackground },
        read = { it.backgroundDetails },
        write = { copy(backgroundDetails = it) },
        fetch = options::background,
        // A skill the picked background gives is no longer a class pick.
        onLoaded = { index, background ->
            if (selectedBackground == index) copy(skills = skills - background.skills) else this
        },
    )

    init {
        loadLists()
    }

    fun onAction(action: CharacterBuilderAction) {
        when (action) {
            is CharacterBuilderAction.StepSelected -> {
                advanceJob?.cancel()
                mutableState.update { state ->
                    if (state.isReachable(action.step)) state.copy(step = action.step) else state
                }
            }
            is CharacterBuilderAction.RacePicked -> {
                mutableState.update { it.copy(selectedRace = action.index) }
                raceDetails.pick(action.index)
            }
            is CharacterBuilderAction.ClassPicked -> {
                // Skills come from the class, so a new class starts with none picked.
                mutableState.update { state ->
                    if (state.selectedClass == action.index) state else state.copy(selectedClass = action.index, skills = emptySet())
                }
                classDetails.pick(action.index)
            }
            is CharacterBuilderAction.BackgroundPicked -> {
                mutableState.update { state ->
                    val given = state.backgroundDetails[action.index]?.valueOrNull()?.skills.orEmpty()
                    state.copy(selectedBackground = action.index, skills = state.skills - given)
                }
                backgroundDetails.pick(action.index)
            }
            is CharacterBuilderAction.MethodSelected -> mutableState.update { state ->
                if (state.method == action.method) {
                    state
                } else {
                    state.copy(method = action.method, scores = AbilityScoreRules.initialScores(action.method))
                }
            }
            is CharacterBuilderAction.ScoreAssigned -> mutableState.update { state ->
                if (state.method != ScoreMethod.StandardArray) {
                    state
                } else {
                    state.copy(scores = AbilityScoreRules.assignStandard(state.scores, action.ability, action.value))
                }
            }
            is CharacterBuilderAction.ScoreChanged -> mutableState.update { state ->
                state.copy(scores = AbilityScoreRules.adjust(state.method, state.scores, action.ability, action.delta))
            }
            is CharacterBuilderAction.SkillToggled -> mutableState.update { state ->
                val chosenClass = state.characterClass.valueOrNull() ?: return@update state
                val skill = action.skill
                when {
                    skill in state.skills -> state.copy(skills = state.skills - skill)
                    skill !in SkillRules.choosable(chosenClass, state.background.valueOrNull()) -> state
                    state.skills.size >= state.skillsRequired -> state
                    else -> state.copy(skills = state.skills + skill)
                }
            }
            is CharacterBuilderAction.NameChanged -> mutableState.update { it.copy(name = action.name) }
            CharacterBuilderAction.Save -> save()
            CharacterBuilderAction.Retry -> {
                loadLists(onlyFailed = true)
                raceDetails.retryFailed()
                classDetails.retryFailed()
                backgroundDetails.retryFailed()
            }
        }
    }

    private fun loadLists(onlyFailed: Boolean = false) {
        val state = mutableState.value
        if (!onlyFailed || state.races is OptionList.Failed) {
            loadList(options::races, raceDetails) { list -> copy(races = list) }
        }
        if (!onlyFailed || state.classes is OptionList.Failed) {
            loadList(options::classes, classDetails) { list -> copy(classes = list) }
        }
        if (!onlyFailed || state.backgrounds is OptionList.Failed) {
            loadList(options::backgrounds, backgroundDetails) { list -> copy(backgrounds = list) }
        }
    }

    /** Loads a list, then the details of every option in it. */
    private fun loadList(
        load: suspend () -> DataResult<List<CharacterOption>, DataError>,
        details: DetailLoader<*>,
        set: CharacterBuilderUiState.(OptionList) -> CharacterBuilderUiState,
    ) {
        mutableState.update { it.set(OptionList.Loading) }
        viewModelScope.launch {
            when (val result = load()) {
                is DataResult.Success -> {
                    mutableState.update { it.set(OptionList.Ready(result.value)) }
                    result.value.forEach { details.load(it.index) }
                }
                is DataResult.Failure -> mutableState.update { it.set(OptionList.Failed(result.error)) }
            }
        }
    }

    private fun save() {
        val state = mutableState.value
        if (!state.canSave) return
        val character = state.preview ?: return
        mutableState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val id = characters.save(character)
            mutableState.update { it.copy(isSaving = false, savedId = id) }
        }
    }

    /**
     * Moves on from [step] after a short pause, if the builder is still on it and it is complete.
     * The pause shows the picked row highlighted, and keeps the tap that picked it from also
     * landing on the next step's list, which appears under the same finger.
     */
    private fun advanceSoon(step: BuilderStep) {
        if (mutableState.value.step != step) return
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(PICK_FEEDBACK_MILLIS)
            mutableState.update { it.advancedFrom(step) }
        }
    }

    /**
     * Loads the details of one kind of option (race, class or background) into the state, each
     * index once. A failed index loads again when asked (a pick or a retry). Once the picked
     * option's details are in, the builder moves on from [step].
     */
    private inner class DetailLoader<T>(
        private val step: BuilderStep,
        private val selected: (CharacterBuilderUiState) -> String?,
        private val read: (CharacterBuilderUiState) -> Map<String, Picked<T>>,
        private val write: CharacterBuilderUiState.(Map<String, Picked<T>>) -> CharacterBuilderUiState,
        private val fetch: suspend (String) -> DataResult<T, DataError>,
        private val onLoaded: CharacterBuilderUiState.(String, T) -> CharacterBuilderUiState = { _, _ -> this },
    ) {
        /** After the user picked [index]: move on now if its details are in, else when they arrive. */
        fun pick(index: String) {
            if (read(mutableState.value)[index] is Picked.Ready) advanceSoon(step) else load(index)
        }

        fun load(index: String) {
            val current = read(mutableState.value)[index]
            if (current is Picked.Loading || current is Picked.Ready) return
            mutableState.update { it.write(read(it) + (index to Picked.Loading(index))) }
            viewModelScope.launch {
                val picked = when (val result = detailLimit.withPermit { fetch(index) }) {
                    is DataResult.Success -> Picked.Ready(index, result.value)
                    is DataResult.Failure -> Picked.Failed(index, result.error)
                }
                mutableState.update { state ->
                    val updated = state.write(read(state) + (index to picked))
                    if (picked is Picked.Ready) updated.onLoaded(index, picked.value) else updated
                }
                if (picked is Picked.Ready && selected(mutableState.value) == index) advanceSoon(step)
            }
        }

        fun retryFailed() {
            read(mutableState.value).filterValues { it is Picked.Failed }.keys.forEach(::load)
        }
    }
}
