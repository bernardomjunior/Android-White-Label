package com.bernardo.whitelabel.sample.dnd.common.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import com.bernardo.whitelabel.sample.dnd.common.domain.Favorite
import com.bernardo.whitelabel.sample.dnd.common.domain.FavoriteKind
import com.bernardo.whitelabel.sample.dnd.common.domain.observeIndexes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
class FavoriteRepositoryImplTest {

    private val database = Room.inMemoryDatabaseBuilder<DndDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()

    private var clock = 0L
    private val repository = FavoriteRepositoryImpl(database.favoriteDao(), now = { ++clock })

    private val goblin = Favorite(FavoriteKind.Monster, "goblin", "Goblin")
    private val fireball = Favorite(FavoriteKind.Spell, "fireball", "Fireball", level = 3)

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun startsEmpty() = runTest {
        assertEquals(emptyList(), repository.observeAll().first())
    }

    @Test
    fun savedFavoritesComeBackNewestFirstWithTheirLevel() = runTest {
        repository.add(goblin)
        repository.add(fireball)

        assertEquals(listOf(fireball, goblin), repository.observeAll().first())
    }

    @Test
    fun addingTheSameFavoriteTwiceKeepsOneRow() = runTest {
        repository.add(goblin)
        repository.add(goblin)

        assertEquals(listOf(goblin), repository.observeAll().first())
    }

    @Test
    fun aMonsterAndASpellWithTheSameIndexAreDifferentFavorites() = runTest {
        val monster = Favorite(FavoriteKind.Monster, "wish", "Wish Monster")
        val spell = Favorite(FavoriteKind.Spell, "wish", "Wish", level = 9)
        repository.add(monster)
        repository.add(spell)

        repository.remove(FavoriteKind.Monster, "wish")

        assertEquals(listOf(spell), repository.observeAll().first())
    }

    @Test
    fun removingDeletesOnlyThatFavoriteAndObserveIndexesFilters() = runTest {
        repository.add(goblin)
        repository.add(fireball)

        assertEquals(setOf("goblin"), repository.observeIndexes(FavoriteKind.Monster).first())

        repository.remove(FavoriteKind.Monster, "goblin")

        assertEquals(listOf(fireball), repository.observeAll().first())
        assertEquals(emptySet(), repository.observeIndexes(FavoriteKind.Monster).first())
    }
}
