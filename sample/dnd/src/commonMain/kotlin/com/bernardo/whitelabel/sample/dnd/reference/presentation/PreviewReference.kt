package com.bernardo.whitelabel.sample.dnd.reference.presentation

import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceDocument
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceEntry
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceFact
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceSection
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle

/** Hardcoded sample data for previews and tests only. */
internal object PreviewReference {

    val classes = listOf(
        ReferenceEntry("barbarian", "Barbarian"),
        ReferenceEntry("bard", "Bard"),
        ReferenceEntry("wizard", "Wizard"),
    )

    val wizard = ReferenceDocument(
        kind = ReferenceKind.Classes,
        index = "wizard",
        name = "Wizard",
        facts = listOf(
            ReferenceFact(FactLabel.HitDie, "d6"),
            ReferenceFact(FactLabel.SavingThrows, "INT, WIS"),
            ReferenceFact(FactLabel.SpellcastingAbility, "INT"),
        ),
        sections = listOf(
            ReferenceSection(SectionTitle.Proficiencies, paragraphs = listOf("Daggers, Darts, Slings, Quarterstaffs")),
            ReferenceSection(
                SectionTitle.StartingEquipment,
                paragraphs = listOf("1 × Spellbook", "(a) a quarterstaff or (b) a dagger"),
            ),
            ReferenceSection(
                heading = "Cantrips",
                paragraphs = listOf("At 1st level, you know three cantrips of your choice from the wizard spell list."),
            ),
        ),
    )
}
