package com.bernardo.whitelabel.sample.dnd.character.domain

import com.bernardo.whitelabel.sample.dnd.common.domain.Ability

/**
 * The 18 skills of the 5e SRD and the ability each one uses. [apiIndex] is the index of the
 * matching proficiency in the API (`skill-athletics`).
 */
enum class Skill(val apiIndex: String, val ability: Ability) {
    Acrobatics("skill-acrobatics", Ability.Dexterity),
    AnimalHandling("skill-animal-handling", Ability.Wisdom),
    Arcana("skill-arcana", Ability.Intelligence),
    Athletics("skill-athletics", Ability.Strength),
    Deception("skill-deception", Ability.Charisma),
    History("skill-history", Ability.Intelligence),
    Insight("skill-insight", Ability.Wisdom),
    Intimidation("skill-intimidation", Ability.Charisma),
    Investigation("skill-investigation", Ability.Intelligence),
    Medicine("skill-medicine", Ability.Wisdom),
    Nature("skill-nature", Ability.Intelligence),
    Perception("skill-perception", Ability.Wisdom),
    Performance("skill-performance", Ability.Charisma),
    Persuasion("skill-persuasion", Ability.Charisma),
    Religion("skill-religion", Ability.Intelligence),
    SleightOfHand("skill-sleight-of-hand", Ability.Dexterity),
    Stealth("skill-stealth", Ability.Dexterity),
    Survival("skill-survival", Ability.Wisdom),
    ;

    companion object {
        /** The skill with this API proficiency index, or null when the index is not a skill. */
        fun fromApiIndex(index: String): Skill? = entries.firstOrNull { it.apiIndex == index }
    }
}
