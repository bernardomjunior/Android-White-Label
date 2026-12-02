package com.bernardo.whitelabel.sample.dnd.tracker.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combat
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combatant
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class CombatRepositoryImplTest {

    private val key = stringPreferencesKey("combat")

    private fun sample(): Combat = Combat()
        .add(Combatant(0, "Elara", CombatantKind.Character, 9, 4, 17, 2, 12))
        .add(Combatant(0, "Goblin", CombatantKind.Monster, 7, 7, null, -1, null, setOf(CombatCondition.Prone)))
        .start()
        .nextTurn()

    @Test
    fun nothingSavedGivesAnEmptyFight() = runTest {
        assertEquals(Combat(), CombatRepositoryImpl(InMemoryPreferences()).load())
    }

    @Test
    fun aSavedFightComesBackExactly() = runTest {
        val store = InMemoryPreferences()
        val combat = sample()

        CombatRepositoryImpl(store).save(combat)

        assertEquals(combat, CombatRepositoryImpl(store).load())
    }

    @Test
    fun damagedTextGivesAnEmptyFight() = runTest {
        val store = InMemoryPreferences()
        store.edit { it[key] = "{not json" }

        assertEquals(Combat(), CombatRepositoryImpl(store).load())
    }

    @Test
    fun unknownKindsAndConditionsAreHandledAndValuesAreRepaired() = runTest {
        val store = InMemoryPreferences()
        store.edit {
            it[key] = """
                {"combatants":[
                  {"id":5,"name":"Odd","kind":"Dragon","maxHitPoints":10,"hitPoints":99,"conditions":["Prone","Sleepy"],"extra":1}
                ],"started":true,"round":0,"activeId":42,"nextId":1}
            """.trimIndent()
        }

        val combat = CombatRepositoryImpl(store).load()

        val odd = combat.combatants.single()
        assertEquals(CombatantKind.Monster, odd.kind)
        assertEquals(10, odd.hitPoints)
        assertEquals(setOf(CombatCondition.Prone), odd.conditions)
        // The active id points at nobody, so the fight is not started; the next id cannot collide with 5.
        assertEquals(false, combat.started)
        assertEquals(null, combat.activeId)
        assertEquals(1, combat.round)
        assertEquals(6, combat.nextId)
    }
}

/** A [DataStore] that keeps its [Preferences] in memory. */
private class InMemoryPreferences : DataStore<Preferences> {
    private val state = MutableStateFlow<Preferences>(emptyPreferences())

    override val data: Flow<Preferences> = state

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        val updated = transform(state.value)
        state.value = updated
        return updated
    }
}
