package com.bernardo.whitelabel.sample.dnd.encounter.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.SystemBackHandler
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryAction
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryScreen
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryViewModel
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.MonsterListState
import com.bernardo.whitelabel.sample.dnd.common.presentation.FilterMenuChip
import com.bernardo.whitelabel.sample.dnd.encounter.domain.Difficulty
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_pick_title
import com.bernardo.whitelabel.sample.dnd.tracker.presentation.TrackerAction
import com.bernardo.whitelabel.sample.dnd.tracker.presentation.TrackerRoute
import com.bernardo.whitelabel.sample.dnd.tracker.presentation.TrackerViewModel
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_recommend_any
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_recommend_value
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** The difficulties a monster can be recommended for (trivial is not a goal). */
private val RecommendableDifficulties = listOf(Difficulty.Easy, Difficulty.Medium, Difficulty.Hard, Difficulty.Deadly)

/**
 * The encounter builder destination. Adding a monster shows the bestiary list as a picker (with
 * its own search, separate from the Bestiary tab) and returns here once one is chosen.
 * Talks to the ViewModels.
 *
 * @param onBack closes the builder.
 */
@Composable
fun EncounterRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<EncounterViewModel>()
    val state by viewModel.state.collectAsState()
    val tracker = koinViewModel<TrackerViewModel>()
    var picking by rememberSaveable { mutableStateOf(false) }
    var tracking by rememberSaveable { mutableStateOf(false) }
    SystemBackHandler(enabled = picking, onBack = { picking = false })
    // Registered before the tracker's own handler, which wins while the tracker's monster picker is open.
    SystemBackHandler(enabled = tracking, onBack = { tracking = false })

    if (tracking) {
        TrackerRoute(onBack = { tracking = false }, modifier = modifier)
    } else if (picking) {
        val picker = koinViewModel<BestiaryViewModel>(key = "encounter-picker")
        val pickerState by picker.state.collectAsState()
        // Follows the party and the monsters already chosen, and the picked difficulty.
        val ratings = state.recommendedRatings
        LaunchedEffect(ratings) { picker.onAction(BestiaryAction.OnlyChallengeRatings(ratings)) }
        BestiaryScreen(
            state = pickerState,
            onAction = picker::onAction,
            onMonsterClick = { index ->
                val name = (pickerState.list as? MonsterListState.Content)
                    ?.monsters?.firstOrNull { it.index == index }?.name ?: index
                viewModel.onAction(EncounterAction.AddMonster(index, name))
                picking = false
            },
            modifier = modifier,
            title = stringResource(Res.string.encounter_pick_title),
            onBack = { picking = false },
            extraFilters = {
                FilterMenuChip(
                    selected = state.recommendFor,
                    options = RecommendableDifficulties,
                    optionLabel = { stringResource(Res.string.encounter_recommend_value, it.label()) },
                    anyLabel = stringResource(Res.string.encounter_recommend_any),
                    onSelected = { viewModel.onAction(EncounterAction.SetRecommendation(it)) },
                )
            },
            showChallengeRatingFilter = state.recommendFor == null,
        )
    } else {
        EncounterScreen(
            state = state,
            onAction = viewModel::onAction,
            onAddMonster = { picking = true },
            onStartCombat = {
                tracker.onAction(TrackerAction.AddEncounter(state.entries))
                tracking = true
            },
            onOpenTracker = { tracking = true },
            onBack = onBack,
            modifier = modifier,
        )
    }
}
