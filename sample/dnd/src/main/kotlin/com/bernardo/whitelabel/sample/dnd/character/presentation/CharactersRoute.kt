package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.ListDetailLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.characters_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.characters_select_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * The characters destination: saved characters and, in the detail pane, either a character's
 * sheet or the builder. Saving replaces the builder with the new character's sheet; deleting
 * closes the sheet. The only character composable that talks to ViewModels.
 *
 * @param onOpenSettings shows a settings button in the list's top bar when non-null.
 */
@Composable
fun CharactersRoute(modifier: Modifier = Modifier, onOpenSettings: (() -> Unit)? = null) {
    // Each "new character" gets its own builder (and ViewModel), so it always starts empty.
    var builderSession by rememberSaveable { mutableIntStateOf(0) }
    ListDetailLayout(
        modifier = modifier,
        list = { selectedKey, onSelect ->
            val viewModel = koinViewModel<CharactersViewModel>()
            val state by viewModel.state.collectAsState()
            CharactersScreen(
                state = state,
                onCharacterClick = { onSelect(CharacterKeys.character(it)) },
                onNewCharacter = {
                    builderSession++
                    onSelect(CharacterKeys.builder(builderSession))
                },
                selectedKey = selectedKey,
                onOpenSettings = onOpenSettings,
            )
        },
        detail = { key, onBack, replace ->
            val characterId = CharacterKeys.characterId(key)
            when {
                CharacterKeys.isBuilder(key) -> {
                    val viewModel = koinViewModel<CharacterBuilderViewModel>(key = "character-$key")
                    val state by viewModel.state.collectAsState()
                    LaunchedEffect(state.savedId) {
                        state.savedId?.let { replace(CharacterKeys.character(it)) }
                    }
                    CharacterBuilderScreen(state = state, onAction = viewModel::onAction, onClose = onBack)
                }
                characterId != null -> {
                    val viewModel = koinViewModel<CharacterSheetViewModel>(key = "character-$key") {
                        parametersOf(characterId)
                    }
                    val state by viewModel.state.collectAsState()
                    CharacterSheetScreen(
                        state = state,
                        onAction = { action ->
                            viewModel.onAction(action)
                            if (action == CharacterSheetAction.Delete) replace(null)
                        },
                        onBack = onBack,
                    )
                }
            }
        },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.characters_select_title),
                message = stringResource(Res.string.characters_select_message),
            )
        },
    )
}
