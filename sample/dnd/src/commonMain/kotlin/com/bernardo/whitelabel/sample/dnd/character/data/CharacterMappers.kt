package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOption
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItem
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOption
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

internal fun ResourceListDto.toOptions(): List<CharacterOption> =
    results.map { CharacterOption(it.index, it.name) }.sortedBy { it.name.lowercase() }

internal fun BuilderRaceDto.toRaceOption() = RaceOption(
    option = CharacterOption(index, name),
    speed = speed,
    abilityBonuses = abilityBonuses
        .mapNotNull { bonus -> Ability.fromApiIndex(bonus.abilityScore.index)?.let { it to bonus.bonus } }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, bonuses) -> bonuses.sum() },
)

/**
 * The skill choice is the first proficiency choice that offers skills (some classes also have a
 * tool or instrument choice, which the builder does not offer yet).
 */
internal fun BuilderClassDto.toClassOption(): ClassOption {
    val skillChoice = proficiencyChoices.firstNotNullOfOrNull { choice ->
        val skills = choice.from?.options.orEmpty().mapNotNull { option -> option.item?.let { Skill.fromApiIndex(it.index) } }
        if (skills.isEmpty()) null else choice.choose to skills.distinct()
    }
    return ClassOption(
        option = CharacterOption(index, name),
        hitDie = hitDie,
        savingThrows = savingThrows.mapNotNull { Ability.fromApiIndex(it.index) }.toSet(),
        skillCount = skillChoice?.first ?: 0,
        skillOptions = skillChoice?.second.orEmpty(),
        equipment = startingEquipment.map { it.toItem() },
        equipmentChoices = startingEquipmentOptions.mapNotNull { it.desc?.takeIf(String::isNotBlank) },
    )
}

internal fun BuilderBackgroundDto.toBackgroundOption() = BackgroundOption(
    option = CharacterOption(index, name),
    skills = startingProficiencies.mapNotNull { Skill.fromApiIndex(it.index) }.toSet(),
    equipment = startingEquipment.map { it.toItem() },
)

private fun CountedRefDto.toItem() = EquipmentItem(name = equipment.name, quantity = quantity)
