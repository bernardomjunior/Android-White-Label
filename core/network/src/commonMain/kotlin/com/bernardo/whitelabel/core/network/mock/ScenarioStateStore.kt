package com.bernardo.whitelabel.core.network.mock

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * In-memory state of every mock scenario. Each scenario starts in [STARTED].
 * Access is serialized so matching and the state change of one call happen together.
 */
internal class ScenarioStateStore {

    /** Read and write access to the states, only valid inside [withStates]. */
    interface States {
        fun current(name: String): String
        fun move(name: String, newState: String)
    }

    private val mutex = Mutex()
    private val states = mutableMapOf<String, String>()

    private val access = object : States {
        override fun current(name: String): String = states[name] ?: STARTED
        override fun move(name: String, newState: String) {
            states[name] = newState
        }
    }

    suspend fun <R> withStates(block: (States) -> R): R = mutex.withLock { block(access) }

    suspend fun current(name: String): String = withStates { it.current(name) }

    /** Puts every scenario back in [STARTED]. */
    suspend fun reset() {
        mutex.withLock { states.clear() }
    }

    companion object {
        const val STARTED = "Started"
    }
}
