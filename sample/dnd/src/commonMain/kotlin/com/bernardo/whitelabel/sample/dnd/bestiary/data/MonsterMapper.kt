package com.bernardo.whitelabel.sample.dnd.bestiary.data

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.AbilityScores
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterTrait
import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

internal fun ResourceListDto.toMonsterSummaries(): List<MonsterSummary> =
    results.map { MonsterSummary(index = it.index, name = it.name) }

/** [origin] is the API's scheme and host; the API sends the image as a path on it. */
internal fun MonsterDto.toMonster(origin: String): Monster = Monster(
    index = index,
    name = name,
    size = size,
    type = type,
    subtype = subtype,
    alignment = alignment,
    armorClass = armorClass.firstOrNull()?.value,
    hitPoints = hitPoints,
    hitDice = hitDice,
    speeds = speed.textEntries(),
    abilityScores = AbilityScores(
        strength = strength,
        dexterity = dexterity,
        constitution = constitution,
        intelligence = intelligence,
        wisdom = wisdom,
        charisma = charisma,
    ),
    challengeRating = challengeRating,
    xp = xp,
    senses = senses.textEntries(),
    languages = languages,
    specialAbilities = specialAbilities.map { it.toTrait() },
    actions = actions.map { it.toTrait() },
    legendaryActions = legendaryActions.map { it.toTrait() },
    reactions = reactions.map { it.toTrait() },
    imageUrl = image?.takeIf { it.isNotBlank() }?.let { origin + it },
)

private fun TraitDto.toTrait() = MonsterTrait(name = name, description = desc)

/** Keeps entries whose value is text or a number; drops flags such as `"hover": true`. */
private fun Map<String, JsonElement>.textEntries(): List<Pair<String, String>> = mapNotNull { (key, value) ->
    val primitive = value as? JsonPrimitive ?: return@mapNotNull null
    if (!primitive.isString && primitive.content in setOf("true", "false")) return@mapNotNull null
    key to primitive.content
}
