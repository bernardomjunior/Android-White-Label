package com.bernardo.whitelabel.core.network.mock

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ScenarioStateStoreTest {

    @Test
    fun everyScenarioStartsInStarted() = runTest {
        val store = ScenarioStateStore()

        assertEquals(ScenarioStateStore.STARTED, store.current("login"))
    }

    @Test
    fun movesAreKeptPerScenario() = runTest {
        val store = ScenarioStateStore()

        store.withStates { it.move("login", "authed") }
        store.withStates { it.move("cart", "full") }

        assertEquals("authed", store.current("login"))
        assertEquals("full", store.current("cart"))
        assertEquals(ScenarioStateStore.STARTED, store.current("other"))
    }

    @Test
    fun resetPutsEveryScenarioBackInStarted() = runTest {
        val store = ScenarioStateStore()
        store.withStates {
            it.move("login", "authed")
            it.move("cart", "full")
        }

        store.reset()

        assertEquals(ScenarioStateStore.STARTED, store.current("login"))
        assertEquals(ScenarioStateStore.STARTED, store.current("cart"))
    }
}
