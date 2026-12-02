package com.bernardo.whitelabel.sample.dnd.character.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOption
import com.bernardo.whitelabel.sample.dnd.character.domain.CharacterOption
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOption
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItem
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOption
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.common.data.FakeNetworkClient
import com.bernardo.whitelabel.sample.dnd.common.data.FakeResponse
import com.bernardo.whitelabel.sample.dnd.common.data.testSrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CharacterOptionsRepositoryImplTest {

    private fun repository(body: String) =
        CharacterOptionsRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Ok(body) }))

    @Test
    fun listsAreSortedByNameFromTheirEndpoints() = runTest {
        val client = FakeNetworkClient {
            FakeResponse.Ok("""{"count":2,"results":[{"index":"sage","name":"Sage"},{"index":"acolyte","name":"Acolyte"}]}""")
        }

        val result = CharacterOptionsRepositoryImpl(testSrdApi(client)).backgrounds()

        assertEquals(
            listOf(CharacterOption("acolyte", "Acolyte"), CharacterOption("sage", "Sage")),
            assertIs<DataResult.Success<List<CharacterOption>>>(result).value,
        )
        assertEquals("/backgrounds", client.requests.single().path)
    }

    @Test
    fun aClassKeepsItsSkillChoiceSavesAndEquipment() = runTest {
        val result = repository(FIGHTER).characterClass("fighter")

        val fighter = assertIs<DataResult.Success<ClassOption>>(result).value
        assertEquals(CharacterOption("fighter", "Fighter"), fighter.option)
        assertEquals(10, fighter.hitDie)
        assertEquals(setOf(Ability.Strength, Ability.Constitution), fighter.savingThrows)
        assertEquals(2, fighter.skillCount)
        assertEquals(listOf(Skill.Acrobatics, Skill.Athletics, Skill.Perception), fighter.skillOptions)
        assertEquals(listOf(EquipmentItem("Longsword"), EquipmentItem("Arrow", 20)), fighter.equipment)
        // A choice without words is left out.
        assertEquals(listOf("(a) chain mail or (b) leather armor"), fighter.equipmentChoices)
    }

    @Test
    fun aToolChoiceBeforeTheSkillChoiceIsSkipped() = runTest {
        val body = """{"index":"monk","name":"Monk","hit_die":8,"proficiency_choices":[
            {"choose":1,"from":{"options":[{"option_type":"reference","item":{"index":"flute","name":"Flute"}}]}},
            {"choose":2,"from":{"options":[{"option_type":"reference","item":{"index":"skill-stealth","name":"Skill: Stealth"}},
                                           {"option_type":"reference","item":{"index":"skill-history","name":"Skill: History"}}]}}]}"""

        val monk = assertIs<DataResult.Success<ClassOption>>(repository(body).characterClass("monk")).value

        assertEquals(2, monk.skillCount)
        assertEquals(listOf(Skill.Stealth, Skill.History), monk.skillOptions)
    }

    @Test
    fun aRaceSumsItsBonusesPerAbility() = runTest {
        val body = """{"index":"human","name":"Human","speed":30,"ability_bonuses":[
            {"ability_score":{"index":"str","name":"STR"},"bonus":1},
            {"ability_score":{"index":"str","name":"STR"},"bonus":1},
            {"ability_score":{"index":"cha","name":"CHA"},"bonus":1},
            {"ability_score":{"index":"luck","name":"LUCK"},"bonus":5}]}"""

        val human = assertIs<DataResult.Success<RaceOption>>(repository(body).race("human")).value

        assertEquals(30, human.speed)
        assertEquals(mapOf(Ability.Strength to 2, Ability.Charisma to 1), human.abilityBonuses)
    }

    @Test
    fun aBackgroundGivesItsSkillsAndEquipment() = runTest {
        val result = repository(ACOLYTE).background("acolyte")

        val acolyte = assertIs<DataResult.Success<BackgroundOption>>(result).value
        assertEquals(setOf(Skill.Insight, Skill.Religion), acolyte.skills)
        assertEquals(listOf(EquipmentItem("Clothes, common"), EquipmentItem("Pouch")), acolyte.equipment)
    }

    @Test
    fun aMissingEntryIsNotFound() = runTest {
        val repository = CharacterOptionsRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(404) }))

        assertEquals(DataResult.Failure(DataError.NotFound), repository.race("gnome"))
    }

    private companion object {
        const val FIGHTER = """{"index":"fighter","name":"Fighter","hit_die":10,
            "saving_throws":[{"index":"str","name":"STR"},{"index":"con","name":"CON"}],
            "proficiency_choices":[{"desc":"Choose two skills","choose":2,"type":"proficiencies","from":{
              "option_set_type":"options_array","options":[
                {"option_type":"reference","item":{"index":"skill-acrobatics","name":"Skill: Acrobatics"}},
                {"option_type":"reference","item":{"index":"skill-athletics","name":"Skill: Athletics"}},
                {"option_type":"reference","item":{"index":"skill-perception","name":"Skill: Perception"}}]}}],
            "starting_equipment":[{"equipment":{"index":"longsword","name":"Longsword"},"quantity":1},
                                  {"equipment":{"index":"arrow","name":"Arrow"},"quantity":20}],
            "starting_equipment_options":[{"desc":"(a) chain mail or (b) leather armor","choose":1,"type":"equipment"},
                                          {"choose":1,"type":"equipment"}]}"""

        const val ACOLYTE = """{"index":"acolyte","name":"Acolyte",
            "starting_proficiencies":[{"index":"skill-insight","name":"Skill: Insight"},{"index":"skill-religion","name":"Skill: Religion"}],
            "starting_equipment":[{"equipment":{"index":"clothes-common","name":"Clothes, common"},"quantity":1},
                                  {"equipment":{"index":"pouch","name":"Pouch"},"quantity":1}]}"""
    }
}
