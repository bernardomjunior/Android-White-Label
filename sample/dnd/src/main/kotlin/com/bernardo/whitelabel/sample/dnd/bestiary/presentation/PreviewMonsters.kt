package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import com.bernardo.whitelabel.sample.dnd.bestiary.domain.AbilityScores
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterSummary
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterTrait

/** Hardcoded sample data for previews only. */
internal object PreviewMonsters {

    val summaries = listOf(
        MonsterSummary("goblin", "Goblin"),
        MonsterSummary("lion", "Lion"),
        MonsterSummary("tarrasque", "Tarrasque"),
        MonsterSummary("young-red-dragon", "Young Red Dragon"),
    )

    val goblin = Monster(
        index = "goblin",
        name = "Goblin",
        size = "Small",
        type = "humanoid",
        subtype = "goblinoid",
        alignment = "neutral evil",
        armorClass = 15,
        hitPoints = 7,
        hitDice = "2d6",
        speeds = listOf("walk" to "30 ft."),
        abilityScores = AbilityScores(8, 14, 10, 10, 8, 8),
        challengeRating = 0.25,
        xp = 50,
        senses = listOf("darkvision" to "60 ft.", "passive_perception" to "9"),
        languages = "Common, Goblin",
        specialAbilities = listOf(
            MonsterTrait("Nimble Escape", "The goblin can take the Disengage or Hide action as a bonus action on each of its turns."),
        ),
        actions = listOf(
            MonsterTrait("Scimitar", "Melee Weapon Attack: +4 to hit, reach 5 ft., one target. Hit: 5 (1d6 + 2) slashing damage."),
            MonsterTrait("Shortbow", "Ranged Weapon Attack: +4 to hit, range 80/320 ft., one target. Hit: 5 (1d6 + 2) piercing damage."),
        ),
        legendaryActions = emptyList(),
        reactions = emptyList(),
    )
}
