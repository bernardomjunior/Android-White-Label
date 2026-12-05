package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterTest {

    // Elf wizard acolyte: STR 8, DEX 14 (+2 elf), CON 13, INT 15, WIS 12, CHA 10; Arcana and History picked.
    private val elara = PreviewCharacters.elara

    @Test
    fun scoresIncludeRacialBonuses() {
        assertEquals(16, elara.score(Ability.Dexterity))
        assertEquals(3, elara.modifier(Ability.Dexterity))
        assertEquals(-1, elara.modifier(Ability.Strength))
    }

    @Test
    fun levelOneNumbers() {
        assertEquals(7, elara.maxHitPoints) // d6 + CON +1
        assertEquals(13, elara.armorClass) // 10 + DEX +3
        assertEquals(3, elara.initiative)
        assertEquals(2, elara.proficiencyBonus)
        assertEquals(11, elara.passivePerception) // 10 + WIS +1, not proficient
    }

    @Test
    fun proficiencyAddsToSavesAndSkills() {
        assertEquals(4, elara.savingThrow(Ability.Intelligence))
        assertEquals(-1, elara.savingThrow(Ability.Strength))
        assertEquals(4, elara.skillBonus(Skill.Arcana))
        assertEquals(3, elara.skillBonus(Skill.Insight)) // from the background
        assertEquals(3, elara.skillBonus(Skill.Stealth)) // DEX, not proficient
    }

    @Test
    fun hitPointsAreAtLeastOne() {
        val frail = elara.copy(baseScores = elara.baseScores + (Ability.Constitution to 1))
        assertEquals(1, frail.maxHitPoints)
    }

    @Test
    fun buildingMergesBackgroundSkillsAndEquipmentAndTrimsTheName() {
        val built = buildCharacter(
            name = "  Elara ",
            race = PreviewCharacters.elf,
            characterClass = PreviewCharacters.wizard,
            background = PreviewCharacters.acolyte,
            method = ScoreMethod.StandardArray,
            baseScores = PreviewCharacters.wizardScores,
            chosenSkills = setOf(Skill.Arcana, Skill.History),
        )

        assertEquals("Elara", built.name)
        assertEquals(setOf(Skill.Arcana, Skill.History, Skill.Insight, Skill.Religion), built.skills)
        assertEquals(listOf("Spellbook", "Clothes, common", "Pouch"), built.equipment.map { it.name })
        assertEquals(30, built.speed)
        assertEquals(6, built.hitDie)
    }

    @Test
    fun backgroundSkillsAreNotChoosableAgain() {
        val wizard = PreviewCharacters.wizard
        val acolyte = PreviewCharacters.acolyte

        assertEquals(
            listOf(Skill.Arcana, Skill.History, Skill.Investigation, Skill.Medicine),
            SkillRules.choosable(wizard, acolyte),
        )
        assertEquals(2, SkillRules.required(wizard, acolyte))
        assertEquals(true, SkillRules.isValid(setOf(Skill.Arcana, Skill.Medicine), wizard, acolyte))
        assertEquals(false, SkillRules.isValid(setOf(Skill.Arcana, Skill.Insight), wizard, acolyte))
        assertEquals(false, SkillRules.isValid(setOf(Skill.Arcana), wizard, acolyte))
    }

    @Test
    fun fewerOpenSkillsThanTheCountLowersWhatIsRequired() {
        val narrow = PreviewCharacters.wizard.copy(skillOptions = listOf(Skill.Insight, Skill.Religion, Skill.Arcana))

        assertEquals(1, SkillRules.required(narrow, PreviewCharacters.acolyte))
        assertEquals(true, SkillRules.isValid(setOf(Skill.Arcana), narrow, PreviewCharacters.acolyte))
    }
}
