package com.bernardo.whitelabel.sample.dnd.spellbook.data

import com.bernardo.whitelabel.sample.dnd.common.data.ResourceListDto
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.SpellSummary

internal fun ResourceListDto.toSpellSummaries(): List<SpellSummary> =
    results.map { SpellSummary(index = it.index, name = it.name, level = it.level ?: 0) }

internal fun SpellDto.toSpell(): Spell = Spell(
    index = index,
    name = name,
    level = level,
    school = school.name,
    castingTime = castingTime,
    range = range,
    components = components,
    material = material,
    duration = duration,
    concentration = concentration,
    ritual = ritual,
    description = desc,
    higherLevel = higherLevel,
    classes = classes.map { it.name },
)
