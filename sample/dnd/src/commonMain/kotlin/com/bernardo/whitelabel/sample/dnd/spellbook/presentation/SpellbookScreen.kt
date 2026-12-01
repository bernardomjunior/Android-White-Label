package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.FavoriteToggle
import com.bernardo.whitelabel.sample.dnd.common.presentation.FilterMenuChip
import com.bernardo.whitelabel.sample.dnd.common.presentation.Monogram
import com.bernardo.whitelabel.sample.dnd.common.presentation.SearchField
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_count
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_empty_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_empty_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_level_any
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_school_any
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_search_placeholder
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_title
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellLevels
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Spell list with search and level and school filters. Stateless: state in, actions out.
 *
 * @param selectedIndex the spell shown in the detail pane (highlighted on wide windows), if any.
 */
@Composable
fun SpellbookScreen(
    state: SpellbookUiState,
    onAction: (SpellbookAction) -> Unit,
    onSpellClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: String? = null,
) {
    val list = state.list
    AppTopBarLayout(
        title = stringResource(Res.string.spellbook_title),
        subtitle = if (list is SpellListState.Content) {
            pluralStringResource(Res.plurals.spellbook_count, list.spells.size, list.spells.size)
        } else {
            null
        },
        modifier = modifier,
    ) {
        SearchField(
            query = state.query,
            onQueryChange = { onAction(SpellbookAction.QueryChanged(it)) },
            placeholder = stringResource(Res.string.spellbook_search_placeholder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterMenuChip(
                selected = state.level,
                options = SpellLevels,
                optionLabel = { spellLevelLabel(it) },
                anyLabel = stringResource(Res.string.spellbook_level_any),
                onSelected = { onAction(SpellbookAction.LevelSelected(it)) },
            )
            FilterMenuChip(
                selected = state.school,
                options = SpellSchool.entries,
                optionLabel = { it.label() },
                anyLabel = stringResource(Res.string.spellbook_school_any),
                onSelected = { onAction(SpellbookAction.SchoolSelected(it)) },
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            when (list) {
                SpellListState.Loading -> LoadingState()
                SpellListState.Empty -> EmptyState(
                    title = stringResource(Res.string.spellbook_empty_title),
                    message = stringResource(Res.string.spellbook_empty_message),
                )
                is SpellListState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = list.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(SpellbookAction.Retry) },
                )
                is SpellListState.Content -> SpellList(
                    spells = list.spells,
                    favorites = state.favorites,
                    selectedIndex = selectedIndex,
                    onSpellClick = onSpellClick,
                    onToggleFavorite = { onAction(SpellbookAction.ToggleFavorite(it)) },
                )
            }
        }
    }
}

@Composable
private fun SpellList(
    spells: List<SpellSummary>,
    favorites: Set<String>,
    selectedIndex: String?,
    onSpellClick: (String) -> Unit,
    onToggleFavorite: (SpellSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(spells, key = { it.index }) { spell ->
            ListItem(
                selected = spell.index == selectedIndex,
                onClick = { onSpellClick(spell.index) },
                modifier = Modifier.fillMaxWidth(),
                leadingContent = { Monogram(spell.level.toString()) },
                supportingContent = { Text(spellLevelLabel(spell.level)) },
                trailingContent = {
                    FavoriteToggle(
                        isFavorite = spell.index in favorites,
                        onToggle = { onToggleFavorite(spell) },
                    )
                },
            ) {
                Text(spell.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SpellbookScreenLoadingPreview() {
    PreviewTheme {
        Surface { SpellbookScreen(state = SpellbookUiState(), onAction = {}, onSpellClick = {}) }
    }
}

@PreviewLightDark
@Composable
private fun SpellbookScreenContentPreview() {
    PreviewTheme {
        Surface {
            SpellbookScreen(
                state = SpellbookUiState(
                    school = SpellSchool.Evocation,
                    list = SpellListState.Content(PreviewSpells.summaries),
                    favorites = setOf("fireball"),
                ),
                onAction = {},
                onSpellClick = {},
                selectedIndex = "fireball",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SpellbookScreenEmptyPreview() {
    PreviewTheme {
        Surface {
            SpellbookScreen(
                state = SpellbookUiState(query = "teleport", level = 1, list = SpellListState.Empty),
                onAction = {},
                onSpellClick = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SpellbookScreenErrorPreview() {
    PreviewTheme {
        Surface {
            SpellbookScreen(
                state = SpellbookUiState(list = SpellListState.Error(DataError.Network)),
                onAction = {},
                onSpellClick = {},
            )
        }
    }
}
