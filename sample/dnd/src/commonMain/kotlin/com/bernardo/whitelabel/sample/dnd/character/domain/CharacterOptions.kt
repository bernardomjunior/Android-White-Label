package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/** A race, class or background to pick from a list: its API index and name. */
data class CharacterOption(val index: String, val name: String)

/** An item and how many. */
data class EquipmentItem(val name: String, val quantity: Int = 1)

/** What the builder needs from a race. Subraces are not offered yet. */
data class RaceOption(
    val option: CharacterOption,
    val speed: Int,
    val abilityBonuses: Map<Ability, Int>,
)

/** What the builder needs from a class at level 1. */
data class ClassOption(
    val option: CharacterOption,
    val hitDie: Int,
    val savingThrows: Set<Ability>,
    /** How many skills to pick from [skillOptions]. */
    val skillCount: Int,
    val skillOptions: List<Skill>,
    val equipment: List<EquipmentItem>,
    /** The equipment choices as the API words them ("(a) a dagger or (b) ..."), settled at the table. */
    val equipmentChoices: List<String>,
)

/** What the builder needs from a background. */
data class BackgroundOption(
    val option: CharacterOption,
    val skills: Set<Skill>,
    val equipment: List<EquipmentItem>,
)
