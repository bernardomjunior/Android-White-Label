package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.core.common.result.DataResult
import com.bernardo.whitelabel.sample.dnd.common.data.FakeNetworkClient
import com.bernardo.whitelabel.sample.dnd.common.data.FakeResponse
import com.bernardo.whitelabel.sample.dnd.common.data.testSrdApi
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSection
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ReferenceRepositoryImplTest {

    private fun repository(body: String) = ReferenceRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Ok(body) }))

    private suspend fun ReferenceRepositoryImpl.load(kind: ReferenceKind, index: String): ReferenceDocument =
        assertIs<DataResult.Success<ReferenceDocument>>(document(kind, index)).value

    private fun ReferenceDocument.fact(label: FactLabel) = facts.firstOrNull { it.label == label }?.value

    private fun ReferenceDocument.section(title: SectionTitle): ReferenceSection? = sections.firstOrNull { it.title == title }

    @Test
    fun aListIsSortedByNameAndRequestedWithoutFilters() = runTest {
        val client = FakeNetworkClient {
            FakeResponse.Ok(
                """{"count":3,"results":[
                   {"index":"wizard","name":"Wizard"},{"index":"bard","name":"Bard"},{"index":"cleric","name":"cleric"}]}""",
            )
        }

        val result = ReferenceRepositoryImpl(testSrdApi(client)).entries(ReferenceKind.Classes)

        assertEquals(
            listOf(ReferenceEntry("bard", "Bard"), ReferenceEntry("cleric", "cleric"), ReferenceEntry("wizard", "Wizard")),
            assertIs<DataResult.Success<List<ReferenceEntry>>>(result).value,
        )
        assertEquals("/classes", client.requests.single().path)
        assertEquals(emptyMap(), client.requests.single().queryParams)
    }

    @Test
    fun aClassShowsItsFactsAndSections() = runTest {
        val document = repository(WIZARD).load(ReferenceKind.Classes, "wizard")

        assertEquals("Wizard", document.name)
        assertEquals("d6", document.fact(FactLabel.HitDie))
        assertEquals("INT, WIS", document.fact(FactLabel.SavingThrows))
        assertEquals("INT", document.fact(FactLabel.SpellcastingAbility))
        assertEquals(listOf("Daggers, Darts"), document.section(SectionTitle.Proficiencies)?.paragraphs)
        assertEquals(
            listOf("Choose two from Arcana, History"),
            document.section(SectionTitle.SkillChoices)?.paragraphs,
        )
        assertEquals(
            listOf("1 × Spellbook", "(a) a quarterstaff or (b) a dagger"),
            document.section(SectionTitle.StartingEquipment)?.paragraphs,
        )
        // Spellcasting rules keep the heading the API gives them.
        assertEquals(listOf("Cantrips"), document.sections.mapNotNull { it.heading })
        assertEquals(listOf("Evocation"), document.section(SectionTitle.Subclasses)?.paragraphs)
    }

    @Test
    fun aRaceShowsSignedAbilityBonusesAndItsTexts() = runTest {
        val document = repository(ELF).load(ReferenceKind.Races, "elf")

        assertEquals("30 ft.", document.fact(FactLabel.Speed))
        assertEquals("Medium", document.fact(FactLabel.Size))
        assertEquals("DEX +2, CON -1", document.fact(FactLabel.AbilityBonuses))
        assertEquals("Common, Elvish", document.fact(FactLabel.Languages))
        assertEquals(listOf("Lives long."), document.section(SectionTitle.Age)?.paragraphs)
        assertEquals(listOf("Darkvision, Trance"), document.section(SectionTitle.Traits)?.paragraphs)
        assertEquals(listOf("High Elf"), document.section(SectionTitle.Subraces)?.paragraphs)
        assertNull(document.section(SectionTitle.Alignment))
    }

    @Test
    fun aWeaponShowsCostWeightDamageAndRange() = runTest {
        val document = repository(LONGSWORD).load(ReferenceKind.Equipment, "longsword")

        assertEquals("Weapon", document.fact(FactLabel.Category))
        assertEquals("Martial Melee", document.fact(FactLabel.WeaponType))
        assertEquals("15 gp", document.fact(FactLabel.Cost))
        assertEquals("3 lb", document.fact(FactLabel.Weight))
        assertEquals("1d8 Slashing", document.fact(FactLabel.Damage))
        assertEquals("1d10 Slashing", document.fact(FactLabel.TwoHandedDamage))
        assertEquals("5 ft.", document.fact(FactLabel.Range))
        assertEquals("Versatile", document.fact(FactLabel.Properties))
        // No description and no contents: no empty sections.
        assertEquals(emptyList(), document.sections)
    }

    @Test
    fun armorAndPacksShowTheirOwnFields() = runTest {
        val armor = repository(ARMOR).load(ReferenceKind.Equipment, "studded-leather-armor")
        val pack = repository(PACK).load(ReferenceKind.Equipment, "burglars-pack")

        assertEquals("12 + Dex", armor.fact(FactLabel.ArmorClass))
        assertEquals("2.5 lb", pack.fact(FactLabel.Weight))
        assertEquals(listOf("1 × Backpack", "2 × Candle"), pack.section(SectionTitle.Contents)?.paragraphs)
        assertEquals(listOf("A pack for burglars."), pack.section(SectionTitle.Description)?.paragraphs)
    }

    @Test
    fun aConditionTurnsItsDashedLinesIntoBullets() = runTest {
        val document = repository(BLINDED).load(ReferenceKind.Conditions, "blinded")

        assertEquals(
            listOf("• Can't see.", "• Attacks have advantage."),
            document.section(SectionTitle.Description)?.paragraphs,
        )
    }

    @Test
    fun aRuleSplitsParagraphsDropsBoldMarksAndNamesItsParent() = runTest {
        val document = repository(TIME).load(ReferenceKind.Rules, "time")

        assertEquals("Adventuring", document.subtitle)
        assertEquals(
            listOf("The scale is **minutes** here.".replace("**", ""), "Then hours."),
            document.section(SectionTitle.Description)?.paragraphs,
        )
        assertNull(document.section(SectionTitle.SubRules))
    }

    @Test
    fun aTopLevelRuleListsItsChildrenAndHasNoDescription() = runTest {
        val document = repository(ADVENTURING).load(ReferenceKind.Rules, "adventuring")

        assertNull(document.subtitle)
        assertNull(document.section(SectionTitle.Description))
        assertEquals(listOf("Time, Movement"), document.section(SectionTitle.SubRules)?.paragraphs)
    }

    @Test
    fun theDocumentIsRequestedFromTheKindsPath() = runTest {
        val client = FakeNetworkClient { FakeResponse.Ok(BLINDED) }

        ReferenceRepositoryImpl(testSrdApi(client)).document(ReferenceKind.Conditions, "blinded")

        assertEquals("/conditions/blinded", client.requests.single().path)
    }

    @Test
    fun failuresAreMappedToDataErrors() = runTest {
        val notFound = ReferenceRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Status(404) }))
        val timeout = ReferenceRepositoryImpl(testSrdApi(FakeNetworkClient { FakeResponse.Timeout }))

        assertEquals(DataError.NotFound, assertIs<DataResult.Failure<DataError>>(notFound.document(ReferenceKind.Races, "x")).error)
        assertEquals(DataError.Network, assertIs<DataResult.Failure<DataError>>(timeout.entries(ReferenceKind.Rules)).error)
        assertTrue(timeout.document(ReferenceKind.Classes, "x") is DataResult.Failure)
    }

    private companion object {
        val WIZARD = """
            {"index":"wizard","name":"Wizard","hit_die":6,
             "proficiency_choices":[{"desc":"Choose two from Arcana, History","choose":2}],
             "proficiencies":[{"index":"daggers","name":"Daggers"},{"index":"darts","name":"Darts"}],
             "saving_throws":[{"index":"int","name":"INT"},{"index":"wis","name":"WIS"}],
             "starting_equipment":[{"equipment":{"index":"spellbook","name":"Spellbook"},"quantity":1}],
             "starting_equipment_options":[{"desc":"(a) a quarterstaff or (b) a dagger","choose":1}],
             "subclasses":[{"index":"evocation","name":"Evocation"}],
             "spellcasting":{"level":1,"spellcasting_ability":{"index":"int","name":"INT"},
               "info":[{"name":"Cantrips","desc":["You know three cantrips."]}]}}
        """.trimIndent()

        val ELF = """
            {"index":"elf","name":"Elf","speed":30,"size":"Medium",
             "ability_bonuses":[{"ability_score":{"index":"dex","name":"DEX"},"bonus":2},
                                {"ability_score":{"index":"con","name":"CON"},"bonus":-1}],
             "age":"Lives long.",
             "languages":[{"index":"common","name":"Common"},{"index":"elvish","name":"Elvish"}],
             "traits":[{"index":"darkvision","name":"Darkvision"},{"index":"trance","name":"Trance"}],
             "subraces":[{"index":"high-elf","name":"High Elf"}]}
        """.trimIndent()

        val LONGSWORD = """
            {"desc":[],"index":"longsword","name":"Longsword",
             "equipment_category":{"index":"weapon","name":"Weapon"},"category_range":"Martial Melee",
             "cost":{"quantity":15,"unit":"gp"},"weight":3,
             "damage":{"damage_dice":"1d8","damage_type":{"index":"slashing","name":"Slashing"}},
             "two_handed_damage":{"damage_dice":"1d10","damage_type":{"index":"slashing","name":"Slashing"}},
             "range":{"normal":5},"properties":[{"index":"versatile","name":"Versatile"}],"contents":[]}
        """.trimIndent()

        val ARMOR = """
            {"index":"studded-leather-armor","name":"Studded Leather Armor",
             "armor_class":{"base":12,"dex_bonus":true,"max_bonus":null}}
        """.trimIndent()

        val PACK = """
            {"index":"burglars-pack","name":"Burglar's Pack","desc":["A pack for burglars."],"weight":2.5,
             "contents":[{"item":{"index":"backpack","name":"Backpack"},"quantity":1},
                         {"item":{"index":"candle","name":"Candle"},"quantity":2}]}
        """.trimIndent()

        val BLINDED = """
            {"index":"blinded","name":"Blinded","desc":["- Can't see.","- Attacks have advantage."]}
        """.trimIndent()

        val TIME = """
            {"index":"time","name":"Time","desc":"The scale is **minutes** here.\n\nThen hours.",
             "parent":{"index":"adventuring","name":"Adventuring"},"children":[]}
        """.trimIndent()

        val ADVENTURING = """
            {"index":"adventuring","name":"Adventuring",
             "children":[{"index":"time","name":"Time"},{"index":"movement","name":"Movement"}]}
        """.trimIndent()
    }
}
