package com.bernardo.whitelabel.sample.dnd.reference.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.ListDetailLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_select_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The reference destination: a list of classes, races, equipment, conditions or rules, and the
 * selected entry, in an adaptive list-detail layout. The only reference composable that talks to
 * ViewModels.
 */
@Composable
fun ReferenceRoute(modifier: Modifier = Modifier) {
    ListDetailLayout(
        modifier = modifier,
        list = { selectedKey, onSelect ->
            val viewModel = koinViewModel<ReferenceViewModel>()
            val state by viewModel.state.collectAsState()
            ReferenceScreen(
                state = state,
                onAction = viewModel::onAction,
                onEntryClick = onSelect,
                selectedKey = selectedKey,
            )
        },
        detail = { key, onBack, _ ->
            val parsed = parseEntryKey(key)
            if (parsed != null) {
                val (kind, index) = parsed
                // One ViewModel per entry.
                val viewModel = koinViewModel<ReferenceDetailViewModel>(key = "reference-$key") {
                    parametersOf(kind, index)
                }
                val state by viewModel.state.collectAsState()
                ReferenceDetailScreen(state = state, onAction = viewModel::onAction, onBack = onBack)
            }
        },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.reference_select_title),
                message = stringResource(Res.string.reference_select_message),
            )
        },
    )
}
