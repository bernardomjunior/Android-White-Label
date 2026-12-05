package com.bernardo.whitelabel.sample.dnd.spellbook.domain

/** An entry of the spell list. [level] 0 is a cantrip. */
data class SpellSummary(
    val index: String,
    val name: String,
    val level: Int,
)

/** A spell's full description. Texts are as the API sends them. */
data class Spell(
    val index: String,
    val name: String,
    val level: Int,
    /** School display name from the API, for example `Evocation`. */
    val school: String,
    val castingTime: String,
    val range: String,
    /** `V`, `S`, `M`. */
    val components: List<String>,
    val material: String?,
    val duration: String,
    val concentration: Boolean,
    val ritual: Boolean,
    /** Description paragraphs. */
    val description: List<String>,
    /** "At higher levels" paragraphs, empty when the spell does not scale. */
    val higherLevel: List<String>,
    /** Class display names, for example `Wizard`. */
    val classes: List<String>,
)

/** Spell levels from cantrip (0) to 9. */
val SpellLevels: List<Int> = (0..9).toList()

/** The eight schools of magic, by API index (used as the `school` filter). */
enum class SpellSchool(val index: String) {
    Abjuration("abjuration"),
    Conjuration("conjuration"),
    Divination("divination"),
    Enchantment("enchantment"),
    Evocation("evocation"),
    Illusion("illusion"),
    Necromancy("necromancy"),
    Transmutation("transmutation"),
}
