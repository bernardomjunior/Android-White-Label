package com.bernardo.whitelabel.sample.dnd.reference.domain

/** The reference resources the app can browse. [path] is the API path (`/classes`). */
enum class ReferenceKind(val path: String) {
    Classes("classes"),
    Races("races"),
    Equipment("equipment"),
    Conditions("conditions"),
    Rules("rules"),
}

/** An entry of a reference list. */
data class ReferenceEntry(
    val index: String,
    val name: String,
)

/** What a fact is about. The UI turns it into a localized label; the value is data from the API. */
enum class FactLabel {
    HitDie,
    SavingThrows,
    SpellcastingAbility,
    Speed,
    Size,
    AbilityBonuses,
    Languages,
    Category,
    Cost,
    Weight,
    WeaponType,
    Damage,
    TwoHandedDamage,
    Range,
    ArmorClass,
    Properties,
}

/** Localized heading of a section, when the section is not titled by the API itself. */
enum class SectionTitle {
    Description,
    Proficiencies,
    SkillChoices,
    StartingEquipment,
    Subclasses,
    Age,
    Alignment,
    SizeDetails,
    LanguageDetails,
    Traits,
    Subraces,
    Contents,
    SubRules,
}

data class ReferenceFact(
    val label: FactLabel,
    val value: String,
)

/**
 * A block of text. It has either a localized [title], or a [heading] that came from the API
 * (a spellcasting rule called "Cantrips"), or neither.
 */
data class ReferenceSection(
    val title: SectionTitle? = null,
    val heading: String? = null,
    val paragraphs: List<String>,
)

/**
 * Any reference entry in one shape, so a single screen shows classes, races, equipment, conditions
 * and rules. Each kind decides in its mapper which facts and sections it fills.
 */
data class ReferenceDocument(
    val kind: ReferenceKind,
    val index: String,
    val name: String,
    /** A short line under the title, for example the parent rule, or null. */
    val subtitle: String? = null,
    val facts: List<ReferenceFact> = emptyList(),
    val sections: List<ReferenceSection> = emptyList(),
)
