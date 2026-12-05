package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItem
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.presentation.PreviewCharacters
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterEntityMappingTest {

    @Test
    fun aCharacterSurvivesTheRoundTrip() {
        val character = PreviewCharacters.elara.copy(
            equipment = listOf(EquipmentItem("Arrow", 20), EquipmentItem("Spellbook")),
        )

        assertEquals(character, character.toEntity(createdAt = 5).toCharacter())
    }

    @Test
    fun theTextColumnsAreReadable() {
        val entity = PreviewCharacters.elara.toEntity(createdAt = 5)

        assertEquals("8,14,13,15,12,10", entity.baseScores)
        assertEquals("0,2,0,0,0,0", entity.racialBonuses)
        assertEquals("int,wis", entity.savingThrows)
        assertEquals("skill-arcana,skill-history,skill-insight,skill-religion", entity.skills)
        assertEquals("1\tSpellbook\n1\tClothes, common\n1\tPouch", entity.equipment)
    }

    @Test
    fun damagedValuesFallBackInsteadOfFailing() {
        val damaged = PreviewCharacters.elara.toEntity(createdAt = 5).copy(
            method = "Rolled",
            baseScores = "15,x",
            savingThrows = "int,luck",
            skills = "skill-arcana,,skill-flying",
            equipment = "Rope\n\n2\tTorch",
        )

        val character = damaged.toCharacter()

        assertEquals(ScoreMethod.Manual, character.method)
        assertEquals(15, character.baseScores[Ability.Strength])
        assertEquals(10, character.baseScores[Ability.Dexterity])
        assertEquals(setOf(Ability.Intelligence), character.savingThrows)
        assertEquals(1, character.skills.size)
        assertEquals(listOf(EquipmentItem("Rope"), EquipmentItem("Torch", 2)), character.equipment)
    }
}
