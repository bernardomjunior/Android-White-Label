package com.bernardo.whitelabel.sample.dnd.character.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
class CharacterRepositoryImplTest {

    private val database = Room.inMemoryDatabaseBuilder<DndDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()

    private var clock = 0L
    private val repository = CharacterRepositoryImpl(database.characterDao(), now = { ++clock })

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun aSavedCharacterComesBackWithItsNewId() = runTest {
        val id = repository.save(PreviewCharacters.elara.copy(id = 0))

        assertTrue(id > 0)
        assertEquals(PreviewCharacters.elara.copy(id = id), repository.observe(id).first())
    }

    @Test
    fun charactersAreListedNewestFirst() = runTest {
        val first = repository.save(PreviewCharacters.elara.copy(id = 0))
        val second = repository.save(PreviewCharacters.brom.copy(id = 0))

        assertEquals(listOf(second, first), repository.observeAll().first().map { it.id })
    }

    @Test
    fun deletingRemovesOnlyThatCharacter() = runTest {
        val first = repository.save(PreviewCharacters.elara.copy(id = 0))
        val second = repository.save(PreviewCharacters.brom.copy(id = 0))

        repository.delete(first)

        assertNull(repository.observe(first).first())
        assertEquals(listOf(second), repository.observeAll().first().map { it.id })
    }
}
