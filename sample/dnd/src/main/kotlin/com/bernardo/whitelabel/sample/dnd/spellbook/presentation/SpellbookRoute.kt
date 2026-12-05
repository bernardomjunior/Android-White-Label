package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.ListDetailLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_select_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The spellbook destination: spell list and description in an adaptive list-detail layout.
 * Talks to ViewModels, together with [SpellDetailRoute].
 */
@Composable
fun SpellbookRoute(modifier: Modifier = Modifier) {
    ListDetailLayout(
        modifier = modifier,
        list = { selectedKey, onSelect ->
            val viewModel = koinViewModel<SpellbookViewModel>()
            val state by viewModel.state.collectAsState()
            SpellbookScreen(
                state = state,
                onAction = viewModel::onAction,
                onSpellClick = onSelect,
                selectedIndex = selectedKey,
            )
        },
        detail = { index, onBack, _ ->SpellDetailRoute(index = index, onBack = onBack) },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.spellbook_select_title),
                message = stringResource(Res.string.spellbook_select_message),
            )
        },
    )
}

/**
 * The description of one spell, with its own ViewModel (one per [index]). Public so other
 * features (favorites) can show it.
 */
@Composable
fun SpellDetailRoute(
    index: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<SpellDetailViewModel>(key = "spell-$index") { parametersOf(index) }
    val state by viewModel.state.collectAsState()
    SpellDetailScreen(state = state, onAction = viewModel::onAction, onBack = onBack, modifier = modifier)
}
