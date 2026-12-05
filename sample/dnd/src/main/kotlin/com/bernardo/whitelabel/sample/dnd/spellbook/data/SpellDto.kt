package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.sample.dnd.common.data.ResourceRefDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Spell detail as the API sends it. Only the fields the app uses; unknown keys are ignored. */
@Serializable
internal data class SpellDto(
    val index: String,
    val name: String,
    val level: Int,
    val school: ResourceRefDto,
    @SerialName("casting_time") val castingTime: String,
    val range: String,
    val components: List<String> = emptyList(),
    val material: String? = null,
    val duration: String,
    val concentration: Boolean = false,
    val ritual: Boolean = false,
    val desc: List<String> = emptyList(),
    @SerialName("higher_level") val higherLevel: List<String> = emptyList(),
    val classes: List<ResourceRefDto> = emptyList(),
)
