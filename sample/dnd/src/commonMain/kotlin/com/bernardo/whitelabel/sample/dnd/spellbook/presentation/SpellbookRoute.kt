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
 * The only spellbook composable that talks to ViewModels.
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
        detail = { index, onBack ->
            // One ViewModel per spell, keyed by its index.
            val viewModel = koinViewModel<SpellDetailViewModel>(key = "spell-$index") { parametersOf(index) }
            val state by viewModel.state.collectAsState()
            SpellDetailScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
        },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.spellbook_select_title),
                message = stringResource(Res.string.spellbook_select_message),
            )
        },
    )
}
