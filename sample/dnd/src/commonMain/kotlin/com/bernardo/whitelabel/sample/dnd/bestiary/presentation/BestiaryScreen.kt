package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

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
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.ChallengeRatings
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.formatChallengeRating
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.FavoriteToggle
import com.bernardo.whitelabel.sample.dnd.common.presentation.FilterMenuChip
import com.bernardo.whitelabel.sample.dnd.common.presentation.Monogram
import com.bernardo.whitelabel.sample.dnd.common.presentation.SearchField
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_count
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_cr_any
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_cr_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_empty_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_empty_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_search_placeholder
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Monster list with search and a challenge rating filter. Stateless: state in, actions out.
 * The large top bar collapses as the list scrolls.
 *
 * @param selectedIndex the monster shown in the detail pane (highlighted on wide windows), if any.
 */
@Composable
fun BestiaryScreen(
    state: BestiaryUiState,
    onAction: (BestiaryAction) -> Unit,
    onMonsterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: String? = null,
) {
    val list = state.list
    AppTopBarLayout(
        title = stringResource(Res.string.bestiary_title),
        subtitle = if (list is MonsterListState.Content) {
            pluralStringResource(Res.plurals.bestiary_count, list.monsters.size, list.monsters.size)
        } else {
            null
        },
        modifier = modifier,
    ) {
        SearchField(
            query = state.query,
            onQueryChange = { onAction(BestiaryAction.QueryChanged(it)) },
            placeholder = stringResource(Res.string.bestiary_search_placeholder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            FilterMenuChip(
                selected = state.challengeRating,
                options = ChallengeRatings,
                optionLabel = { stringResource(Res.string.bestiary_cr_value, formatChallengeRating(it)) },
                anyLabel = stringResource(Res.string.bestiary_cr_any),
                onSelected = { onAction(BestiaryAction.ChallengeRatingSelected(it)) },
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            when (list) {
                MonsterListState.Loading -> LoadingState()
                MonsterListState.Empty -> EmptyState(
                    title = stringResource(Res.string.bestiary_empty_title),
                    message = stringResource(Res.string.bestiary_empty_message),
                )
                is MonsterListState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = list.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(BestiaryAction.Retry) },
                )
                is MonsterListState.Content -> MonsterList(
                    monsters = list.monsters,
                    favorites = state.favorites,
                    selectedIndex = selectedIndex,
                    onMonsterClick = onMonsterClick,
                    onToggleFavorite = { onAction(BestiaryAction.ToggleFavorite(it)) },
                )
            }
        }
    }
}

@Composable
private fun MonsterList(
    monsters: List<MonsterSummary>,
    favorites: Set<String>,
    selectedIndex: String?,
    onMonsterClick: (String) -> Unit,
    onToggleFavorite: (MonsterSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(monsters, key = { it.index }) { monster ->
            // Expressive single-selection list item: selected colors and shape morphing come from Material.
            ListItem(
                selected = monster.index == selectedIndex,
                onClick = { onMonsterClick(monster.index) },
                modifier = Modifier.fillMaxWidth(),
                leadingContent = { Monogram(monster.name.take(1).uppercase()) },
                trailingContent = {
                    FavoriteToggle(
                        isFavorite = monster.index in favorites,
                        onToggle = { onToggleFavorite(monster) },
                    )
                },
            ) {
                Text(monster.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun BestiaryScreenLoadingPreview() {
    PreviewTheme {
        Surface { BestiaryScreen(state = BestiaryUiState(), onAction = {}, onMonsterClick = {}) }
    }
}

@PreviewLightDark
@Composable
private fun BestiaryScreenContentPreview() {
    PreviewTheme {
        Surface {
            BestiaryScreen(
                state = BestiaryUiState(
                    challengeRating = 0.25,
                    list = MonsterListState.Content(PreviewMonsters.summaries),
                    favorites = setOf("goblin"),
                ),
                onAction = {},
                onMonsterClick = {},
                selectedIndex = "lion",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BestiaryScreenEmptyPreview() {
    PreviewTheme {
        Surface {
            BestiaryScreen(
                state = BestiaryUiState(query = "beholder", list = MonsterListState.Empty),
                onAction = {},
                onMonsterClick = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun BestiaryScreenErrorPreview() {
    PreviewTheme {
        Surface {
            BestiaryScreen(
                state = BestiaryUiState(list = MonsterListState.Error(DataError.Network)),
                onAction = {},
                onMonsterClick = {},
            )
        }
    }
}
