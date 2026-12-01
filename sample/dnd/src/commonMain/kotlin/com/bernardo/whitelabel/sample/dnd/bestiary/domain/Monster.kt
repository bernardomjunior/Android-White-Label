package com.bernardo.whitelabel.sample.dnd.bestiary.domain

/** An entry of the monster list. */
data class MonsterSummary(
    val index: String,
    val name: String,
)

/** A monster's stat block. Texts (size, type, descriptions) are as the API sends them. */
data class Monster(
    val index: String,
    val name: String,
    val size: String,
    val type: String,
    val subtype: String?,
    val alignment: String,
    val armorClass: Int?,
    val hitPoints: Int,
    val hitDice: String,
    /** Movement modes in API order, for example `walk` to `30 ft.`. */
    val speeds: List<Pair<String, String>>,
    val abilityScores: AbilityScores,
    val challengeRating: Double,
    val xp: Int,
    /** Senses in API order, values already as text (`passive_perception` to `13`). */
    val senses: List<Pair<String, String>>,
    val languages: String,
    val specialAbilities: List<MonsterTrait>,
    val actions: List<MonsterTrait>,
    val legendaryActions: List<MonsterTrait>,
    val reactions: List<MonsterTrait>,
    /** Full URL of the picture, or null when the monster has none. */
    val imageUrl: String? = null,
)

/**
 * What a list row shows about a monster beyond its name. The list endpoint only returns names, so
 * a brief is taken from the monster's detail (loaded, and cached, as the row comes into view).
 */
data class MonsterBrief(
    val type: String,
    val challengeRating: Double,
    val imageUrl: String?,
)

fun Monster.toBrief() = MonsterBrief(type = type, challengeRating = challengeRating, imageUrl = imageUrl)

/** A named block of rules text: a trait, an action, a reaction. */
data class MonsterTrait(
    val name: String,
    val description: String,
)

data class AbilityScores(
    val strength: Int,
    val dexterity: Int,
    val constitution: Int,
    val intelligence: Int,
    val wisdom: Int,
    val charisma: Int,
) {
    /** The six scores in the usual stat block order. */
    val all: List<Int> get() = listOf(strength, dexterity, constitution, intelligence, wisdom, charisma)
}

/** The 5e ability modifier: `floor((score - 10) / 2)`. */
fun abilityModifier(score: Int): Int = (score - 10).floorDiv(2)
