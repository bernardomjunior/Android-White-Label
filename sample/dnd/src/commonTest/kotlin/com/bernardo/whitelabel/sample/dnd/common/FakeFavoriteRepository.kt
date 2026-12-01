package com.bernardo.whitelabel.sample.dnd.common

import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/** In-memory [FavoriteRepository]; the newest favorite is first, as in the real one. */
internal class FakeFavoriteRepository(initial: List<Favorite> = emptyList()) : FavoriteRepository {

    private val favorites = MutableStateFlow(initial)

    val current: List<Favorite> get() = favorites.value

    override fun observeAll(): Flow<List<Favorite>> = favorites

    override suspend fun add(favorite: Favorite) {
        favorites.update { listOf(favorite) + it.filterNot { other -> other.sameEntryAs(favorite) } }
    }

    override suspend fun remove(kind: FavoriteKind, index: String) {
        favorites.update { list -> list.filterNot { it.kind == kind && it.index == index } }
    }

    private fun Favorite.sameEntryAs(other: Favorite) = kind == other.kind && index == other.index
}
