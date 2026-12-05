package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.common.data.ResourceRefDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Only the fields the builder reads; unknown keys are ignored. The reference feature has its own
// DTOs for the same endpoints because it reads other fields (features do not share folders).

@Serializable
internal data class BuilderClassDto(
    val index: String,
    val name: String,
    @SerialName("hit_die") val hitDie: Int = 0,
    @SerialName("saving_throws") val savingThrows: List<ResourceRefDto> = emptyList(),
    @SerialName("proficiency_choices") val proficiencyChoices: List<ChoiceDto> = emptyList(),
    @SerialName("starting_equipment") val startingEquipment: List<CountedRefDto> = emptyList(),
    @SerialName("starting_equipment_options") val startingEquipmentOptions: List<ChoiceDto> = emptyList(),
)

@Serializable
internal data class BuilderRaceDto(
    val index: String,
    val name: String,
    val speed: Int = 0,
    @SerialName("ability_bonuses") val abilityBonuses: List<BonusDto> = emptyList(),
)

@Serializable
internal data class BuilderBackgroundDto(
    val index: String,
    val name: String,
    @SerialName("starting_proficiencies") val startingProficiencies: List<ResourceRefDto> = emptyList(),
    @SerialName("starting_equipment") val startingEquipment: List<CountedRefDto> = emptyList(),
)

@Serializable
internal data class BonusDto(
    @SerialName("ability_score") val abilityScore: ResourceRefDto,
    val bonus: Int,
)

@Serializable
internal data class CountedRefDto(
    val equipment: ResourceRefDto,
    val quantity: Int = 1,
)

/** An API "choice": pick [choose] from [from]. Only plain references are read from the options. */
@Serializable
internal data class ChoiceDto(
    val desc: String? = null,
    val choose: Int = 0,
    val from: OptionSetDto? = null,
)

@Serializable
internal data class OptionSetDto(
    val options: List<OptionDto> = emptyList(),
)

@Serializable
internal data class OptionDto(
    @SerialName("option_type") val optionType: String? = null,
    /** Present when [optionType] is `reference`. */
    val item: ResourceRefDto? = null,
)
