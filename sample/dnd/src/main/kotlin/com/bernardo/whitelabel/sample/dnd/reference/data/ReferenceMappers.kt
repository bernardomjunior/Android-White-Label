package com.bernardo.whitelabel.sample.dnd.reference.data

import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFact
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSection
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

internal fun ResourceListDto.toReferenceEntries(): List<ReferenceEntry> =
    results.map { ReferenceEntry(index = it.index, name = it.name) }.sortedBy { it.name.lowercase() }

internal fun ClassDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Classes,
    index = index,
    name = name,
    facts = listOfNotNull(
        ReferenceFact(FactLabel.HitDie, "d$hitDie").takeIf { hitDie > 0 },
        savingThrows.names().takeIf { it.isNotEmpty() }?.let { ReferenceFact(FactLabel.SavingThrows, it) },
        spellcasting?.ability?.let { ReferenceFact(FactLabel.SpellcastingAbility, it.name) },
    ),
    sections = buildList {
        section(SectionTitle.Proficiencies, proficiencies.names())
        section(SectionTitle.SkillChoices, proficiencyChoices.map { it.desc })
        section(
            SectionTitle.StartingEquipment,
            startingEquipment.map { "${it.quantity} × ${it.equipment.name}" } + startingEquipmentOptions.map { it.desc },
        )
        // Each spellcasting rule keeps the heading the API gives it ("Cantrips", "Spellbook", ...).
        spellcasting?.info?.forEach { info ->
            add(ReferenceSection(heading = info.name, paragraphs = info.desc))
        }
        section(SectionTitle.Subclasses, subclasses.names())
    },
)

internal fun RaceDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Races,
    index = index,
    name = name,
    facts = listOfNotNull(
        ReferenceFact(FactLabel.Speed, "$speed ft.").takeIf { speed > 0 },
        size?.let { ReferenceFact(FactLabel.Size, it) },
        abilityBonuses
            .joinToString { "${it.abilityScore.name} ${formatBonus(it.bonus)}" }
            .takeIf { it.isNotEmpty() }
            ?.let { ReferenceFact(FactLabel.AbilityBonuses, it) },
        languages.names().takeIf { it.isNotEmpty() }?.let { ReferenceFact(FactLabel.Languages, it) },
    ),
    sections = buildList {
        section(SectionTitle.Age, listOfNotNull(age))
        section(SectionTitle.Alignment, listOfNotNull(alignment))
        section(SectionTitle.SizeDetails, listOfNotNull(sizeDescription))
        section(SectionTitle.LanguageDetails, listOfNotNull(languageDescription))
        section(SectionTitle.Traits, traits.names())
        section(SectionTitle.Subraces, subraces.names())
    },
)

internal fun EquipmentDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Equipment,
    index = index,
    name = name,
    facts = listOfNotNull(
        category?.let { ReferenceFact(FactLabel.Category, it.name) },
        categoryRange?.let { ReferenceFact(FactLabel.WeaponType, it) },
        cost?.let { ReferenceFact(FactLabel.Cost, "${formatNumber(it.quantity)} ${it.unit}") },
        weight?.takeIf { it > 0 }?.let { ReferenceFact(FactLabel.Weight, "${formatNumber(it)} lb") },
        damage?.let { ReferenceFact(FactLabel.Damage, it.describe()) },
        twoHandedDamage?.let { ReferenceFact(FactLabel.TwoHandedDamage, it.describe()) },
        range?.describe()?.let { ReferenceFact(FactLabel.Range, it) },
        armorClass?.let { ReferenceFact(FactLabel.ArmorClass, it.describe()) },
        properties.names().takeIf { it.isNotEmpty() }?.let { ReferenceFact(FactLabel.Properties, it) },
    ),
    sections = buildList {
        section(SectionTitle.Description, desc)
        section(SectionTitle.Contents, contents.map { "${it.quantity} × ${it.item.name}" })
    },
)

internal fun ConditionDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Conditions,
    index = index,
    name = name,
    // The API writes each effect as a "- " bullet.
    sections = buildList { section(SectionTitle.Description, desc.map { "• " + it.removePrefix("- ") }) },
)

internal fun RuleDto.toDocument(): ReferenceDocument = ReferenceDocument(
    kind = ReferenceKind.Rules,
    index = index,
    name = name,
    subtitle = parent?.name,
    sections = buildList {
        // Paragraphs are split on blank lines, and the API's markdown bold marks are dropped.
        section(
            SectionTitle.Description,
            desc.orEmpty().split("\n\n").map { it.replace("**", "").trim() },
        )
        section(SectionTitle.SubRules, children.names())
    },
)

private fun List<com.bernardo.whitelabel.sample.dnd.common.data.ResourceRefDto>.names(): String =
    joinToString { it.name }

/** Adds a section, or nothing when there is no text to show. */
private fun MutableList<ReferenceSection>.section(title: SectionTitle, paragraphs: List<String>) {
    val text = paragraphs.filter { it.isNotBlank() }
    if (text.isNotEmpty()) add(ReferenceSection(title = title, paragraphs = text))
}

/** A single-line value as one paragraph: skipped when empty. */
private fun MutableList<ReferenceSection>.section(title: SectionTitle, value: String) {
    if (value.isNotBlank()) section(title, listOf(value))
}

private fun DamageDto.describe(): String = listOfNotNull(dice, type?.name).joinToString(" ")

private fun RangeDto.describe(): String? = when {
    normal != null && long != null -> "$normal/$long ft."
    normal != null -> "$normal ft."
    else -> null
}

private fun ArmorClassInfoDto.describe(): String {
    val dex = when {
        !dexBonus -> ""
        maxBonus != null -> " + Dex (max $maxBonus)"
        else -> " + Dex"
    }
    return "$base$dex"
}

/** `+2`, `-1`. */
private fun formatBonus(bonus: Int): String = if (bonus >= 0) "+$bonus" else bonus.toString()

/** `15.0` as `15`, `2.5` as `2.5`. */
private fun formatNumber(value: Double): String =
    if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
