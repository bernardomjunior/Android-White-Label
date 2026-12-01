package com.bernardo.whitelabel.sample.dnd.favorites.presentation

import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind

/** Everything the favorites list screen shows. */
sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data class Content(val monsters: List<Favorite>, val spells: List<Favorite>) : FavoritesUiState
}

sealed interface FavoritesAction {
    data class Remove(val favorite: Favorite) : FavoritesAction
}

/** The key that identifies a favorite in the list-detail layout: `Monster/goblin`. */
internal fun Favorite.key(): String = "${kind.name}/$index"

/** Inverse of [key], or null for a malformed key. */
internal fun parseFavoriteKey(key: String): Pair<FavoriteKind, String>? {
    val kind = FavoriteKind.entries.firstOrNull { key.startsWith("${it.name}/") } ?: return null
    return kind to key.removePrefix("${kind.name}/")
}
