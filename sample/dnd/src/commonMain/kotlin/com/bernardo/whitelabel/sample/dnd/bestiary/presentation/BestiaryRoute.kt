package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.ListDetailLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_select_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The bestiary destination: monster list and stat block in an adaptive list-detail layout.
 * The only bestiary composable that talks to ViewModels.
 */
@Composable
fun BestiaryRoute(modifier: Modifier = Modifier) {
    ListDetailLayout(
        modifier = modifier,
        list = { selectedKey, onSelect ->
            val viewModel = koinViewModel<BestiaryViewModel>()
            val state by viewModel.state.collectAsState()
            BestiaryScreen(
                state = state,
                onAction = viewModel::onAction,
                onMonsterClick = onSelect,
                selectedIndex = selectedKey,
            )
        },
        detail = { index, onBack ->
            // One ViewModel per monster, keyed by its index.
            val viewModel = koinViewModel<MonsterDetailViewModel>(key = "monster-$index") { parametersOf(index) }
            val state by viewModel.state.collectAsState()
            MonsterDetailScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
        },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.bestiary_select_title),
                message = stringResource(Res.string.bestiary_select_message),
            )
        },
    )
}
