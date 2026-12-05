package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.ChallengeRatings
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterBrief
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.formatChallengeRating
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.AvatarImage
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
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
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_open
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_encounter
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_row_info
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Monster list with search and a challenge rating filter. Stateless: state in, actions out.
 * The large top bar collapses as the list scrolls.
 *
 * @param selectedIndex the monster shown in the detail pane (highlighted on wide windows), if any.
 * @param title the top bar title (the encounter builder reuses this screen as its monster picker).
 * @param onBack shows a back arrow in the top bar when non-null.
 * @param onOpenEncounter shows an encounter builder button in the top bar when non-null.
 * @param extraFilters more filter chips, shown before the challenge rating one.
 * @param showChallengeRatingFilter false hides the challenge rating chip (when [extraFilters] limit the ratings).
 */
@Composable
fun BestiaryScreen(
    state: BestiaryUiState,
    onAction: (BestiaryAction) -> Unit,
    onMonsterClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: String? = null,
    title: String = stringResource(Res.string.bestiary_title),
    onBack: (() -> Unit)? = null,
    onOpenEncounter: (() -> Unit)? = null,
    extraFilters: (@Composable () -> Unit)? = null,
    showChallengeRatingFilter: Boolean = true,
) {
    val list = state.list
    AppTopBarLayout(
        title = title,
        subtitle = if (list is MonsterListState.Content) {
            pluralStringResource(Res.plurals.bestiary_count, list.monsters.size, list.monsters.size)
        } else {
            null
        },
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (onOpenEncounter != null) {
                IconButton(onClick = onOpenEncounter) {
                    Icon(
                        painterResource(Res.drawable.ic_encounter),
                        contentDescription = stringResource(Res.string.encounter_open),
                    )
                }
            }
        },
        modifier = modifier,
    ) {
        SearchField(
            query = state.query,
            onQueryChange = { onAction(BestiaryAction.QueryChanged(it)) },
            placeholder = stringResource(Res.string.bestiary_search_placeholder),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            extraFilters?.invoke()
            if (showChallengeRatingFilter) {
                FilterMenuChip(
                    selected = state.challengeRating,
                    options = ChallengeRatings,
                    optionLabel = { stringResource(Res.string.bestiary_cr_value, formatChallengeRating(it)) },
                    anyLabel = stringResource(Res.string.bestiary_cr_any),
                    onSelected = { onAction(BestiaryAction.ChallengeRatingSelected(it)) },
                )
            }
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
                    briefs = state.briefs,
                    selectedIndex = selectedIndex,
                    onMonsterClick = onMonsterClick,
                    onToggleFavorite = { onAction(BestiaryAction.ToggleFavorite(it)) },
                    onRowShown = { onAction(BestiaryAction.RowShown(it)) },
                )
            }
        }
    }
}

@Composable
private fun MonsterList(
    monsters: List<MonsterSummary>,
    favorites: Set<String>,
    briefs: Map<String, MonsterBrief>,
    selectedIndex: String?,
    onMonsterClick: (String) -> Unit,
    onToggleFavorite: (MonsterSummary) -> Unit,
    onRowShown: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(monsters, key = { it.index }) { monster ->
            // Rows are only composed near the screen, so this loads details for what the user sees.
            LaunchedEffect(monster.index) { onRowShown(monster.index) }
            val brief = briefs[monster.index]
            // Expressive single-selection list item: selected colors and shape morphing come from Material.
            ListItem(
                colors = pageListItemColors(),
                selected = monster.index == selectedIndex,
                onClick = { onMonsterClick(monster.index) },
                modifier = Modifier.fillMaxWidth(),
                leadingContent = {
                    AvatarImage(
                        imageUrl = brief?.imageUrl,
                        fallback = { Monogram(monster.name.take(1).uppercase()) },
                    )
                },
                supportingContent = brief?.let { info ->
                    {
                        Text(
                            stringResource(
                                Res.string.monster_row_info,
                                info.type.replaceFirstChar { it.uppercase() },
                                formatChallengeRating(info.challengeRating),
                            ),
                        )
                    }
                },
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
                    briefs = mapOf(
                        "goblin" to MonsterBrief(type = "humanoid", challengeRating = 0.25, imageUrl = null),
                        "lion" to MonsterBrief(type = "beast", challengeRating = 1.0, imageUrl = null),
                    ),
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
