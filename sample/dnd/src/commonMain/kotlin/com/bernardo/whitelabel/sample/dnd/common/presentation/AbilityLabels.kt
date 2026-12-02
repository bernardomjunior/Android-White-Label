package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_charisma
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_constitution
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_dexterity
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_intelligence
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_strength
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_wisdom
import org.jetbrains.compose.resources.stringResource

/** Ability modifier with an explicit sign: `+2`, `-1`, `+0`. */
internal fun formatModifier(modifier: Int): String = if (modifier >= 0) "+$modifier" else modifier.toString()

/** The ability's short label (`STR`, `DEX`, ...), localized. */
@Composable
internal fun Ability.shortLabel(): String = stringResource(
    when (this) {
        Ability.Strength -> Res.string.ability_strength
        Ability.Dexterity -> Res.string.ability_dexterity
        Ability.Constitution -> Res.string.ability_constitution
        Ability.Intelligence -> Res.string.ability_intelligence
        Ability.Wisdom -> Res.string.ability_wisdom
        Ability.Charisma -> Res.string.ability_charisma
    },
)
