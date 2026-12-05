package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.common.presentation.Monogram
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_new
import com.bernardo.whitelabel.sample.dnd.generated.resources.characters_count
import com.bernardo.whitelabel.sample.dnd.generated.resources.characters_empty_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.characters_empty_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.characters_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_settings
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_add
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_settings
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The saved characters and a button to create one. Stateless: state in, actions out.
 *
 * @param selectedKey the detail pane's key (highlighted on wide windows), if any.
 * @param onCharacterClick receives the character's id.
 * @param onOpenSettings shows a settings button in the top bar when non-null.
 */
@Composable
fun CharactersScreen(
    state: CharactersUiState,
    onCharacterClick: (Long) -> Unit,
    onNewCharacter: () -> Unit,
    modifier: Modifier = Modifier,
    selectedKey: String? = null,
    onOpenSettings: (() -> Unit)? = null,
) {
    AppTopBarLayout(
        title = stringResource(Res.string.characters_title),
        subtitle = (state as? CharactersUiState.Content)?.let {
            pluralStringResource(Res.plurals.characters_count, it.characters.size, it.characters.size)
        },
        actions = {
            if (onOpenSettings != null) {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        painterResource(Res.drawable.ic_settings),
                        contentDescription = stringResource(Res.string.destination_settings),
                    )
                }
            }
        },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state) {
                CharactersUiState.Loading -> LoadingState()
                CharactersUiState.Empty -> EmptyState(
                    title = stringResource(Res.string.characters_empty_title),
                    message = stringResource(Res.string.characters_empty_message),
                )
                is CharactersUiState.Content -> CharacterList(state.characters, selectedKey, onCharacterClick)
            }
            ExtendedFloatingActionButton(
                onClick = onNewCharacter,
                icon = { Icon(painterResource(Res.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(Res.string.character_new)) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
    }
}

@Composable
private fun CharacterList(
    characters: List<Character>,
    selectedKey: String?,
    onCharacterClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        // Room at the bottom so the last row is not hidden under the button.
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(characters, key = { it.id }) { character ->
            ListItem(
                colors = pageListItemColors(),
                selected = CharacterKeys.character(character.id) == selectedKey,
                onClick = { onCharacterClick(character.id) },
                modifier = Modifier.fillMaxWidth(),
                leadingContent = { Monogram(character.name.take(1).uppercase()) },
                supportingContent = { Text(subtitleOf(character)) },
            ) {
                Text(character.name, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CharactersScreenLoadingPreview() {
    PreviewTheme { Surface { CharactersScreen(CharactersUiState.Loading, onCharacterClick = {}, onNewCharacter = {}) } }
}

@PreviewLightDark
@Composable
private fun CharactersScreenContentPreview() {
    PreviewTheme {
        Surface {
            CharactersScreen(
                state = CharactersUiState.Content(listOf(PreviewCharacters.elara, PreviewCharacters.brom)),
                onCharacterClick = {},
                onNewCharacter = {},
                selectedKey = CharacterKeys.character(PreviewCharacters.elara.id),
                onOpenSettings = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharactersScreenEmptyPreview() {
    PreviewTheme { Surface { CharactersScreen(CharactersUiState.Empty, onCharacterClick = {}, onNewCharacter = {}) } }
}
