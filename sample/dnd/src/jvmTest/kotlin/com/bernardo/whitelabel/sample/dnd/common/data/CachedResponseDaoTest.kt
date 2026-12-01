package com.bernardo.whitelabel.sample.dnd.common.data

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.bernardo.whitelabel.sample.dnd.common.data.cache.CachedResponseEntity
import com.bernardo.whitelabel.sample.dnd.common.data.db.DndDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Runs the real Room database (in memory, bundled SQLite) on the JVM. */
class CachedResponseDaoTest {

    private val database = Room.inMemoryDatabaseBuilder<DndDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()

    private val dao = database.cachedResponseDao()

    @AfterTest
    fun tearDown() = database.close()

    @Test
    fun anUnknownKeyHasNoEntry() = runTest {
        assertNull(dao.get("/monsters"))
    }

    @Test
    fun anEntryIsStoredAndReadBack() = runTest {
        val entry = CachedResponseEntity("/monsters?name=gob", """{"count":0,"results":[]}""", fetchedAt = 42)

        dao.put(entry)

        assertEquals(entry, dao.get("/monsters?name=gob"))
    }

    @Test
    fun puttingTheSameKeyAgainReplacesTheEntry() = runTest {
        dao.put(CachedResponseEntity("/monsters", "old", fetchedAt = 1))
        dao.put(CachedResponseEntity("/monsters", "new", fetchedAt = 2))

        assertEquals(CachedResponseEntity("/monsters", "new", fetchedAt = 2), dao.get("/monsters"))
    }

    @Test
    fun clearRemovesEverything() = runTest {
        dao.put(CachedResponseEntity("/a", "1", fetchedAt = 1))
        dao.put(CachedResponseEntity("/b", "2", fetchedAt = 1))

        dao.clear()

        assertNull(dao.get("/a"))
        assertNull(dao.get("/b"))
    }
}
