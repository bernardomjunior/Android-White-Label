package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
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
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.presentation.AvatarImage
import com.bernardo.whitelabel.sample.dnd.common.presentation.FavoriteToggle
import com.bernardo.whitelabel.sample.dnd.common.presentation.Monogram
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_count
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_empty_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_empty_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_section_monsters
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_section_spells
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_title
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.spellLevelLabel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * Saved monsters and spells, in two groups. Stateless: state in, actions out.
 *
 * @param selectedKey the favorite shown in the detail pane (highlighted on wide windows), if any.
 * @param onFavoriteClick receives the favorite's key (see `Favorite.key`).
 */
@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    onAction: (FavoritesAction) -> Unit,
    onFavoriteClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    selectedKey: String? = null,
) {
    AppTopBarLayout(
        title = stringResource(Res.string.favorites_title),
        subtitle = (state as? FavoritesUiState.Content)?.let {
            val count = it.monsters.size + it.spells.size
            pluralStringResource(Res.plurals.favorites_count, count, count)
        },
        modifier = modifier,
    ) {
        when (state) {
            FavoritesUiState.Loading -> LoadingState()
            FavoritesUiState.Empty -> EmptyState(
                title = stringResource(Res.string.favorites_empty_title),
                message = stringResource(Res.string.favorites_empty_message),
            )
            is FavoritesUiState.Content -> FavoritesList(
                state = state,
                selectedKey = selectedKey,
                onFavoriteClick = onFavoriteClick,
                onRemove = { onAction(FavoritesAction.Remove(it)) },
                onMonsterShown = { onAction(FavoritesAction.MonsterShown(it)) },
            )
        }
    }
}

@Composable
private fun FavoritesList(
    state: FavoritesUiState.Content,
    selectedKey: String?,
    onFavoriteClick: (String) -> Unit,
    onRemove: (Favorite) -> Unit,
    onMonsterShown: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        section(Res.string.favorites_section_monsters, state.monsters, selectedKey, onFavoriteClick, onRemove) { monster ->
            // Rows are only composed near the screen, so this loads pictures for what the user sees.
            LaunchedEffect(monster.index) { onMonsterShown(monster.index) }
            AvatarImage(
                imageUrl = state.monsterImages[monster.index],
                fallback = { Monogram(monster.name.take(1).uppercase()) },
            )
        }
        section(Res.string.favorites_section_spells, state.spells, selectedKey, onFavoriteClick, onRemove)
    }
}

/** A titled group of favorites; [leading] draws the picture of each row, when the group has one. */
private fun LazyListScope.section(
    title: StringResource,
    favorites: List<Favorite>,
    selectedKey: String?,
    onFavoriteClick: (String) -> Unit,
    onRemove: (Favorite) -> Unit,
    leading: (@Composable (Favorite) -> Unit)? = null,
) {
    if (favorites.isEmpty()) return
    item(key = title.key) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).heading(),
        )
    }
    items(favorites, key = { it.key() }) { favorite ->
        ListItem(
            colors = pageListItemColors(),
            selected = favorite.key() == selectedKey,
            onClick = { onFavoriteClick(favorite.key()) },
            modifier = Modifier.fillMaxWidth(),
            leadingContent = leading?.let { draw -> { draw(favorite) } },
            supportingContent = favorite.level?.let { level -> { Text(spellLevelLabel(level)) } },
            trailingContent = { FavoriteToggle(isFavorite = true, onToggle = { onRemove(favorite) }) },
        ) {
            Text(favorite.name, style = MaterialTheme.typography.titleMedium)
        }
    }
}

private val previewFavorites = FavoritesUiState.Content(
    monsters = listOf(Favorite(FavoriteKind.Monster, "goblin", "Goblin"), Favorite(FavoriteKind.Monster, "lion", "Lion")),
    spells = listOf(Favorite(FavoriteKind.Spell, "fireball", "Fireball", level = 3)),
)

@PreviewLightDark
@Composable
private fun FavoritesScreenLoadingPreview() {
    PreviewTheme { Surface { FavoritesScreen(FavoritesUiState.Loading, onAction = {}, onFavoriteClick = {}) } }
}

@PreviewLightDark
@Composable
private fun FavoritesScreenContentPreview() {
    PreviewTheme {
        Surface {
            FavoritesScreen(
                state = previewFavorites,
                onAction = {},
                onFavoriteClick = {},
                selectedKey = "Spell/fireball",
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun FavoritesScreenEmptyPreview() {
    PreviewTheme { Surface { FavoritesScreen(FavoritesUiState.Empty, onAction = {}, onFavoriteClick = {}) } }
}
