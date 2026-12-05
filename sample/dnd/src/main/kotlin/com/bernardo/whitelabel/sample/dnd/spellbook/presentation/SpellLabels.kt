package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_abjuration
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_conjuration
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_divination
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_enchantment
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_evocation
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_illusion
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_necromancy
import com.bernardo.whitelabel.sample.dnd.generated.resources.school_transmutation
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_level_cantrip
import com.bernardo.whitelabel.sample.dnd.generated.resources.spellbook_level_value
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSchool
import org.jetbrains.compose.resources.stringResource

/** `Cantrip` for level 0, `Level 3` otherwise. */
@Composable
internal fun spellLevelLabel(level: Int): String =
    if (level == 0) stringResource(Res.string.spellbook_level_cantrip) else stringResource(Res.string.spellbook_level_value, level)

@Composable
internal fun SpellSchool.label(): String = stringResource(
    when (this) {
        SpellSchool.Abjuration -> Res.string.school_abjuration
        SpellSchool.Conjuration -> Res.string.school_conjuration
        SpellSchool.Divination -> Res.string.school_divination
        SpellSchool.Enchantment -> Res.string.school_enchantment
        SpellSchool.Evocation -> Res.string.school_evocation
        SpellSchool.Illusion -> Res.string.school_illusion
        SpellSchool.Necromancy -> Res.string.school_necromancy
        SpellSchool.Transmutation -> Res.string.school_transmutation
    },
)
