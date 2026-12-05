package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.bernardo.whitelabel.core.ui.adaptive.ListDetailLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.MonsterDetailRoute
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.favorites_select_title
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellDetailRoute
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The favorites destination: saved entries in an adaptive list-detail layout. The detail pane
 * shows the monster or spell through the public detail routes of the bestiary and spellbook
 * features, so this feature composes them instead of duplicating their screens.
 */
@Composable
fun FavoritesRoute(modifier: Modifier = Modifier) {
    ListDetailLayout(
        modifier = modifier,
        list = { selectedKey, onSelect ->
            val viewModel = koinViewModel<FavoritesViewModel>()
            val state by viewModel.state.collectAsState()
            FavoritesScreen(
                state = state,
                onAction = viewModel::onAction,
                onFavoriteClick = onSelect,
                selectedKey = selectedKey,
            )
        },
        detail = { key, onBack, _ ->
            when (val parsed = parseFavoriteKey(key)) {
                null -> Unit
                else -> when (parsed.first) {
                    FavoriteKind.Monster -> MonsterDetailRoute(index = parsed.second, onBack = onBack)
                    FavoriteKind.Spell -> SpellDetailRoute(index = parsed.second, onBack = onBack)
                }
            }
        },
        emptyDetail = {
            EmptyState(
                title = stringResource(Res.string.favorites_select_title),
                message = stringResource(Res.string.favorites_select_message),
            )
        },
    )
}
