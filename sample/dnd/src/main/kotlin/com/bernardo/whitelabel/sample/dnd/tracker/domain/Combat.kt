package com.bernardo.whitelabel.sample.dnd.tracker.domain

/** The 15 conditions of the 5e rules a combatant can be under. */
enum class CombatCondition {
    Blinded, Charmed, Deafened, Exhaustion, Frightened, Grappled, Incapacitated, Invisible,
    Paralyzed, Petrified, Poisoned, Prone, Restrained, Stunned, Unconscious,
}

enum class CombatantKind { Monster, Character }

/**
 * One creature in the fight.
 *
 * @param id unique inside a [Combat] (given by [Combat.add]).
 * @param initiative the initiative total (the roll plus [dexModifier]), or null when not set yet.
 * @param dexModifier breaks ties between equal initiatives (higher goes first).
 * @param armorClass shown for reference, null when unknown.
 */
data class Combatant(
    val id: Int,
    val name: String,
    val kind: CombatantKind,
    val maxHitPoints: Int,
    val hitPoints: Int,
    val initiative: Int?,
    val dexModifier: Int,
    val armorClass: Int?,
    val conditions: Set<CombatCondition> = emptySet(),
) {
    val isDefeated: Boolean get() = hitPoints <= 0
}

/**
 * A fight: the combatants, the round and whose turn it is. Immutable: every change returns a new
 * [Combat], so the rules are plain functions that are easy to test.
 *
 * @param activeId the combatant whose turn it is, null until the fight [started].
 */
data class Combat(
    val combatants: List<Combatant> = emptyList(),
    val started: Boolean = false,
    val round: Int = 1,
    val activeId: Int? = null,
    val nextId: Int = 1,
) {
    /** Turn order: highest initiative first, then highest Dexterity modifier, then who was added first. No initiative goes last. */
    val order: List<Combatant>
        get() = combatants.sortedWith(
            compareByDescending<Combatant> { it.initiative ?: Int.MIN_VALUE }
                .thenByDescending { it.dexModifier }
                .thenBy { it.id },
        )

    val active: Combatant? get() = combatants.firstOrNull { it.id == activeId }

    /** Adds a creature; [draft]'s own id is ignored. */
    fun add(draft: Combatant): Combat = copy(
        combatants = combatants + draft.copy(
            id = nextId,
            hitPoints = draft.hitPoints.coerceIn(0, draft.maxHitPoints),
        ),
        nextId = nextId + 1,
    )

    fun setInitiative(id: Int, initiative: Int?): Combat = change(id) { it.copy(initiative = initiative) }

    /** Takes [amount] hit points away (never below 0). A negative amount does nothing. */
    fun damage(id: Int, amount: Int): Combat =
        change(id) { it.copy(hitPoints = (it.hitPoints - amount.coerceAtLeast(0)).coerceAtLeast(0)) }

    /** Gives back [amount] hit points (never above the maximum). A negative amount does nothing. */
    fun heal(id: Int, amount: Int): Combat =
        change(id) { it.copy(hitPoints = (it.hitPoints + amount.coerceAtLeast(0)).coerceAtMost(it.maxHitPoints)) }

    fun toggleCondition(id: Int, condition: CombatCondition): Combat = change(id) {
        it.copy(conditions = if (condition in it.conditions) it.conditions - condition else it.conditions + condition)
    }

    /** Fills in the initiative of everyone who has none: `d20 + Dexterity modifier`, with [rollD20] giving the d20. */
    fun rollMissingInitiatives(rollD20: () -> Int): Combat =
        copy(combatants = combatants.map { if (it.initiative == null) it.copy(initiative = rollD20() + it.dexModifier) else it })

    /** Removes a creature. If it was the active one, the turn passes to whoever comes next. */
    fun remove(id: Int): Combat {
        val remaining = combatants.filterNot { it.id == id }
        val newActive = when {
            activeId != id -> activeId
            else -> {
                val ordered = order
                val position = ordered.indexOfFirst { it.id == id }
                ordered.drop(position + 1).firstOrNull()?.id ?: ordered.firstOrNull { it.id != id }?.id
            }
        }
        return copy(combatants = remaining, activeId = newActive.takeIf { remaining.isNotEmpty() })
    }

    /** Starts round 1 with the first creature in [order]. Nothing happens without combatants. */
    fun start(): Combat {
        val first = order.firstOrNull() ?: return this
        return copy(started = true, round = 1, activeId = first.id)
    }

    /**
     * Passes the turn to the next creature in [order]; after the last one a new round starts.
     * Defeated monsters are skipped (a character at 0 hit points still takes turns, for death saves).
     * If everyone would be skipped, the turn goes to the next creature anyway.
     */
    fun nextTurn(): Combat {
        if (!started) return this
        val ordered = order
        if (ordered.isEmpty()) return this
        val current = ordered.indexOfFirst { it.id == activeId }
        // No valid active creature (should not happen): begin again from the first one.
        if (current < 0) return copy(activeId = ordered.first().id)
        var position = current
        var round = this.round
        repeat(ordered.size) {
            position = (position + 1) % ordered.size
            if (position == 0) round++
            val candidate = ordered[position]
            if (!(candidate.isDefeated && candidate.kind == CombatantKind.Monster)) {
                return copy(activeId = candidate.id, round = round)
            }
        }
        // Everyone is a defeated monster: move one step so the turn still advances.
        val step = (current + 1) % ordered.size
        return copy(activeId = ordered[step].id, round = if (step == 0) this.round + 1 else this.round)
    }

    /** Ends the fight: back to round 1 with no active turn. Combatants stay as they are. */
    fun end(): Combat = copy(started = false, round = 1, activeId = null)

    /** Removes everyone and ends the fight. */
    fun clear(): Combat = Combat()

    private fun change(id: Int, transform: (Combatant) -> Combatant): Combat =
        copy(combatants = combatants.map { if (it.id == id) transform(it) else it })
}

/**
 * Names for [count] new copies of [base], given the names already in the fight: `Goblin` alone, or
 * `Goblin 1`, `Goblin 2`, ... continuing after the highest number in use (a plain `Goblin` counts as 1).
 */
fun numberedNames(base: String, existing: List<String>, count: Int): List<String> {
    if (count <= 0) return emptyList()
    val inUse = existing.mapNotNull { name ->
        when {
            name == base -> 1
            name.startsWith("$base ") -> name.removePrefix("$base ").toIntOrNull()
            else -> null
        }
    }
    if (inUse.isEmpty() && count == 1) return listOf(base)
    val start = (inUse.maxOrNull() ?: 0) + 1
    return (start until start + count).map { "$base $it" }
}
