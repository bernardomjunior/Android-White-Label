package com.bernardo.whitelabel.sample.dnd.reference.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.SearchField
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_close_search
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_search
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_close
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_search
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_count
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_empty_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_empty_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_search_placeholder
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_title
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * A reference list (classes, races, equipment, conditions or rules) with a kind selector and a
 * search. Stateless: state in, actions out.
 *
 * @param selectedKey the entry shown in the detail pane (highlighted on wide windows), if any.
 * @param onEntryClick receives the entry's key (see `entryKey`).
 */
@Composable
fun ReferenceScreen(
    state: ReferenceUiState,
    onAction: (ReferenceAction) -> Unit,
    onEntryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedKey: String? = null,
) {
    val list = state.list
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    // Opening an entry ends the search: the keyboard must not follow the user to the detail, and the
    // field is closed too, because showing it again on the way back would reopen the keyboard.
    val openEntry: (String) -> Unit = { key ->
        if (state.isSearchOpen) {
            focusManager.clearFocus()
            keyboard?.hide()
            onAction(ReferenceAction.SearchClosed)
        }
        onEntryClick(key)
    }
    AppTopBarLayout(
        title = stringResource(Res.string.reference_title),
        subtitle = (list as? ReferenceListState.Content)?.let {
            pluralStringResource(Res.plurals.reference_count, it.entries.size, it.entries.size)
        },
        actions = {
            if (state.isSearchOpen) {
                IconButton(onClick = { onAction(ReferenceAction.SearchClosed) }) {
                    Icon(painterResource(Res.drawable.ic_close), contentDescription = stringResource(Res.string.action_close_search))
                }
            } else {
                IconButton(onClick = { onAction(ReferenceAction.SearchOpened) }) {
                    Icon(painterResource(Res.drawable.ic_search), contentDescription = stringResource(Res.string.action_search))
                }
            }
        },
        modifier = modifier,
    ) {
        AnimatedVisibility(visible = state.isSearchOpen) {
            val focusRequester = remember { FocusRequester() }
            SearchField(
                query = state.query,
                onQueryChange = { onAction(ReferenceAction.QueryChanged(it)) },
                placeholder = stringResource(Res.string.reference_search_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .focusRequester(focusRequester),
            )
            // Opening the search puts the cursor in the field, so the keyboard comes up at once.
            LaunchedEffect(Unit) { focusRequester.requestFocus() }
        }
        KindSelector(
            selected = state.kind,
            onSelected = { onAction(ReferenceAction.KindSelected(it)) },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            when (list) {
                ReferenceListState.Loading -> LoadingState()
                ReferenceListState.Empty -> EmptyState(
                    title = stringResource(Res.string.reference_empty_title),
                    message = stringResource(Res.string.reference_empty_message),
                )
                is ReferenceListState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = list.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(ReferenceAction.Retry) },
                )
                is ReferenceListState.Content -> EntryList(
                    kind = state.kind,
                    entries = list.entries,
                    selectedKey = selectedKey,
                    onEntryClick = openEntry,
                )
            }
        }
    }
}

/** One chip per kind; the chips wrap onto more lines when they do not fit the width. */
@Composable
private fun KindSelector(
    selected: ReferenceKind,
    onSelected: (ReferenceKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ReferenceKind.entries.forEach { kind ->
            FilterChip(
                selected = kind == selected,
                onClick = { onSelected(kind) },
                label = { Text(kind.label()) },
            )
        }
    }
}

@Composable
private fun EntryList(
    kind: ReferenceKind,
    entries: List<ReferenceEntry>,
    selectedKey: String?,
    onEntryClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(entries, key = { entryKey(kind, it.index) }) { entry ->
            val key = entryKey(kind, entry.index)
            ListItem(
                colors = pageListItemColors(),
                selected = key == selectedKey,
                onClick = { onEntryClick(key) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(entry.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ReferenceScreenLoadingPreview() {
    PreviewTheme { Surface { ReferenceScreen(ReferenceUiState(), onAction = {}, onEntryClick = {}) } }
}

@PreviewLightDark
@Composable
private fun ReferenceScreenContentPreview() {
    PreviewTheme {
        Surface {
            ReferenceScreen(
                state = ReferenceUiState(list = ReferenceListState.Content(PreviewReference.classes)),
                onAction = {},
                onEntryClick = {},
                selectedKey = "Classes/bard",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ReferenceScreenEmptyPreview() {
    PreviewTheme {
        Surface {
            ReferenceScreen(
                state = ReferenceUiState(
                    kind = ReferenceKind.Rules,
                    query = "zzz",
                    isSearchOpen = true,
                    list = ReferenceListState.Empty,
                ),
                onAction = {},
                onEntryClick = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ReferenceScreenErrorPreview() {
    PreviewTheme {
        Surface {
            ReferenceScreen(
                state = ReferenceUiState(list = ReferenceListState.Error(DataError.Network)),
                onAction = {},
                onEntryClick = {},
            )
        }
    }
}
