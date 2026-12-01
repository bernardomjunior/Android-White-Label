package com.bernardo.whitelabel.sample.dnd.common.data

import com.bernardo.whitelabel.sample.dnd.common.data.db.FavoriteDao
import com.bernardo.whitelabel.sample.dnd.common.data.db.FavoriteEntity
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Room-backed [FavoriteRepository]. [now] returns epoch milliseconds (replaceable in tests). */
internal class FavoriteRepositoryImpl(
    private val dao: FavoriteDao,
    private val now: () -> Long,
) : FavoriteRepository {

    override fun observeAll(): Flow<List<Favorite>> =
        dao.observeAll().map { entities -> entities.map { it.toFavorite() } }

    override suspend fun add(favorite: Favorite) {
        dao.upsert(
            FavoriteEntity(
                kind = favorite.kind.name,
                apiIndex = favorite.index,
                name = favorite.name,
                level = favorite.level,
                addedAt = now(),
            ),
        )
    }

    override suspend fun remove(kind: FavoriteKind, index: String) {
        dao.delete(kind.name, index)
    }
}

private fun FavoriteEntity.toFavorite() = Favorite(
    kind = FavoriteKind.valueOf(kind),
    index = apiIndex,
    name = name,
    level = level,
)
