package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.sample.dnd.common.data.ResourceRefDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Only the fields the app shows; unknown keys are ignored.

@Serializable
internal data class ClassDto(
    val index: String,
    val name: String,
    @SerialName("hit_die") val hitDie: Int = 0,
    @SerialName("saving_throws") val savingThrows: List<ResourceRefDto> = emptyList(),
    val proficiencies: List<ResourceRefDto> = emptyList(),
    @SerialName("proficiency_choices") val proficiencyChoices: List<DescDto> = emptyList(),
    @SerialName("starting_equipment") val startingEquipment: List<CountedEquipmentDto> = emptyList(),
    @SerialName("starting_equipment_options") val startingEquipmentOptions: List<DescDto> = emptyList(),
    val subclasses: List<ResourceRefDto> = emptyList(),
    val spellcasting: SpellcastingDto? = null,
)

@Serializable
internal data class DescDto(val desc: String = "")

@Serializable
internal data class CountedEquipmentDto(
    val equipment: ResourceRefDto,
    val quantity: Int = 1,
)

@Serializable
internal data class SpellcastingDto(
    @SerialName("spellcasting_ability") val ability: ResourceRefDto? = null,
    val info: List<SpellcastingInfoDto> = emptyList(),
)

@Serializable
internal data class SpellcastingInfoDto(
    val name: String,
    val desc: List<String> = emptyList(),
)

@Serializable
internal data class RaceDto(
    val index: String,
    val name: String,
    val speed: Int = 0,
    val size: String? = null,
    @SerialName("ability_bonuses") val abilityBonuses: List<AbilityBonusDto> = emptyList(),
    val age: String? = null,
    val alignment: String? = null,
    @SerialName("size_description") val sizeDescription: String? = null,
    val languages: List<ResourceRefDto> = emptyList(),
    @SerialName("language_desc") val languageDescription: String? = null,
    val traits: List<ResourceRefDto> = emptyList(),
    val subraces: List<ResourceRefDto> = emptyList(),
)

@Serializable
internal data class AbilityBonusDto(
    @SerialName("ability_score") val abilityScore: ResourceRefDto,
    val bonus: Int,
)

@Serializable
internal data class EquipmentDto(
    val index: String,
    val name: String,
    val desc: List<String> = emptyList(),
    @SerialName("equipment_category") val category: ResourceRefDto? = null,
    @SerialName("category_range") val categoryRange: String? = null,
    val cost: CostDto? = null,
    val weight: Double? = null,
    val damage: DamageDto? = null,
    @SerialName("two_handed_damage") val twoHandedDamage: DamageDto? = null,
    val range: RangeDto? = null,
    @SerialName("armor_class") val armorClass: ArmorClassInfoDto? = null,
    val properties: List<ResourceRefDto> = emptyList(),
    val contents: List<PackItemDto> = emptyList(),
)

@Serializable
internal data class CostDto(val quantity: Double, val unit: String)

@Serializable
internal data class DamageDto(
    @SerialName("damage_dice") val dice: String,
    @SerialName("damage_type") val type: ResourceRefDto? = null,
)

@Serializable
internal data class RangeDto(val normal: Int? = null, val long: Int? = null)

@Serializable
internal data class ArmorClassInfoDto(
    val base: Int,
    @SerialName("dex_bonus") val dexBonus: Boolean = false,
    @SerialName("max_bonus") val maxBonus: Int? = null,
)

@Serializable
internal data class PackItemDto(
    val item: ResourceRefDto,
    val quantity: Int = 1,
)

@Serializable
internal data class ConditionDto(
    val index: String,
    val name: String,
    val desc: List<String> = emptyList(),
)

@Serializable
internal data class RuleDto(
    val index: String,
    val name: String,
    /** One text with paragraphs separated by blank lines and `**bold**` marks. Absent on top-level rules. */
    val desc: String? = null,
    val parent: ResourceRefDto? = null,
    val children: List<ResourceRefDto> = emptyList(),
)
