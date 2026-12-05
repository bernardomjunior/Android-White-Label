package com.bernardo.whitelabel.sample.dnd.bestiary.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/** Monster detail as the API sends it. Only the fields the app uses; unknown keys are ignored. */
@Serializable
internal data class MonsterDto(
    val index: String,
    val name: String,
    val size: String,
    val type: String,
    val subtype: String? = null,
    val alignment: String,
    @SerialName("armor_class") val armorClass: List<ArmorClassDto> = emptyList(),
    @SerialName("hit_points") val hitPoints: Int,
    @SerialName("hit_dice") val hitDice: String,
    // Values are usually strings ("30 ft.") but can be booleans ("hover": true).
    val speed: Map<String, JsonElement> = emptyMap(),
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int,
    // Values are strings ("60 ft.") or numbers (passive_perception).
    val senses: Map<String, JsonElement> = emptyMap(),
    val languages: String = "",
    @SerialName("challenge_rating") val challengeRating: Double,
    val xp: Int = 0,
    @SerialName("special_abilities") val specialAbilities: List<TraitDto> = emptyList(),
    val actions: List<TraitDto> = emptyList(),
    @SerialName("legendary_actions") val legendaryActions: List<TraitDto> = emptyList(),
    val reactions: List<TraitDto> = emptyList(),
    /** Path on the API host (`/api/images/monsters/lion.png`), absent for monsters without a picture. */
    val image: String? = null,
)

@Serializable
internal data class ArmorClassDto(
    val type: String? = null,
    val value: Int,
)

@Serializable
internal data class TraitDto(
    val name: String,
    val desc: String = "",
)
