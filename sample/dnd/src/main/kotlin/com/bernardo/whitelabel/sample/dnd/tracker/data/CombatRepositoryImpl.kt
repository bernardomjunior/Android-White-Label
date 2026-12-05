package com.bernardo.whitelabel.sample.dnd.tracker.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combat
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatRepository
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combatant
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * [CombatRepository] on DataStore Preferences: the whole fight is one JSON text. Damaged text, or
 * values from a newer version, give an empty fight instead of a crash.
 */
internal class CombatRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : CombatRepository {

    override suspend fun load(): Combat {
        val text = dataStore.data.first()[COMBAT] ?: return Combat()
        return try {
            json.decodeFromString<CombatDto>(text).toCombat()
        } catch (_: Exception) {
            Combat()
        }
    }

    override suspend fun save(combat: Combat) {
        dataStore.edit { it[COMBAT] = json.encodeToString(CombatDto.from(combat)) }
    }

    private companion object {
        val COMBAT = stringPreferencesKey("combat")
        val json = Json { ignoreUnknownKeys = true }
    }
}

@Serializable
internal data class CombatDto(
    val combatants: List<CombatantDto> = emptyList(),
    val started: Boolean = false,
    val round: Int = 1,
    val activeId: Int? = null,
    val nextId: Int = 1,
) {
    fun toCombat(): Combat {
        // Ids must stay unique and below nextId, or new combatants could collide with saved ones.
        val list = combatants.map { it.toCombatant() }
        val safeNextId = maxOf(nextId, (list.maxOfOrNull { it.id } ?: 0) + 1)
        val active = activeId?.takeIf { id -> list.any { it.id == id } }
        return Combat(
            combatants = list,
            started = started && active != null,
            round = round.coerceAtLeast(1),
            activeId = active,
            nextId = safeNextId,
        )
    }

    companion object {
        fun from(combat: Combat) = CombatDto(
            combatants = combat.combatants.map(CombatantDto::from),
            started = combat.started,
            round = combat.round,
            activeId = combat.activeId,
            nextId = combat.nextId,
        )
    }
}

@Serializable
internal data class CombatantDto(
    val id: Int,
    val name: String,
    val kind: String,
    val maxHitPoints: Int,
    val hitPoints: Int,
    val initiative: Int? = null,
    val dexModifier: Int = 0,
    val armorClass: Int? = null,
    val conditions: List<String> = emptyList(),
) {
    fun toCombatant() = Combatant(
        id = id,
        name = name,
        kind = CombatantKind.entries.firstOrNull { it.name == kind } ?: CombatantKind.Monster,
        maxHitPoints = maxHitPoints.coerceAtLeast(1),
        hitPoints = hitPoints.coerceIn(0, maxHitPoints.coerceAtLeast(1)),
        initiative = initiative,
        dexModifier = dexModifier,
        armorClass = armorClass,
        conditions = conditions.mapNotNull { name -> CombatCondition.entries.firstOrNull { it.name == name } }.toSet(),
    )

    companion object {
        fun from(combatant: Combatant) = CombatantDto(
            id = combatant.id,
            name = combatant.name,
            kind = combatant.kind.name,
            maxHitPoints = combatant.maxHitPoints,
            hitPoints = combatant.hitPoints,
            initiative = combatant.initiative,
            dexModifier = combatant.dexModifier,
            armorClass = combatant.armorClass,
            conditions = combatant.conditions.map { it.name },
        )
    }
}
