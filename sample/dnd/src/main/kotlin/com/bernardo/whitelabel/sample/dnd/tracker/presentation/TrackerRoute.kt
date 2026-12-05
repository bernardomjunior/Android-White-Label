package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.SystemBackHandler
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryScreen
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryViewModel
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.MonsterListState
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_pick_monster_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The combat tracker. Adding a monster shows the bestiary list as a picker (with its own search)
 * and returns here once one is chosen. Talks to the ViewModels.
 *
 * @param onBack closes the tracker.
 */
@Composable
fun TrackerRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<TrackerViewModel>()
    val state by viewModel.state.collectAsState()
    var picking by rememberSaveable { mutableStateOf(false) }
    SystemBackHandler(enabled = picking, onBack = { picking = false })

    if (picking) {
        val picker = koinViewModel<BestiaryViewModel>(key = "tracker-picker")
        val pickerState by picker.state.collectAsState()
        BestiaryScreen(
            state = pickerState,
            onAction = picker::onAction,
            onMonsterClick = { index ->
                val name = (pickerState.list as? MonsterListState.Content)
                    ?.monsters?.firstOrNull { it.index == index }?.name ?: index
                viewModel.onAction(TrackerAction.AddMonster(index, name))
                picking = false
            },
            modifier = modifier,
            title = stringResource(Res.string.tracker_pick_monster_title),
            onBack = { picking = false },
        )
    } else {
        TrackerScreen(
            state = state,
            onAction = viewModel::onAction,
            onAddMonster = { picking = true },
            onBack = onBack,
            modifier = modifier,
        )
    }
}
