package com.bernardo.whitelabel.sample.dnd.reference.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_ability_bonuses
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_armor_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_category
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_cost
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_damage
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_hit_die
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_languages
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_properties
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_range
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_saving_throws
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_size
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_speed
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_spellcasting_ability
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_two_handed_damage
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_weapon_type
import com.bernardo.whitelabel.sample.dnd.generated.resources.fact_weight
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_kind_classes
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_kind_conditions
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_kind_equipment
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_kind_races
import com.bernardo.whitelabel.sample.dnd.generated.resources.reference_kind_rules
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_age
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_alignment
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_contents
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_description
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_language_details
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_proficiencies
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_size_details
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_skill_choices
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_starting_equipment
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_sub_rules
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_subclasses
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_subraces
import com.bernardo.whitelabel.sample.dnd.generated.resources.section_traits
import com.bernardo.whitelabel.sample.dnd.reference.domain.FactLabel
import com.bernardo.whitelabel.sample.dnd.reference.domain.ReferenceKind
import com.bernardo.whitelabel.sample.dnd.reference.domain.SectionTitle
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ReferenceKind.label(): String = stringResource(
    when (this) {
        ReferenceKind.Classes -> Res.string.reference_kind_classes
        ReferenceKind.Races -> Res.string.reference_kind_races
        ReferenceKind.Equipment -> Res.string.reference_kind_equipment
        ReferenceKind.Conditions -> Res.string.reference_kind_conditions
        ReferenceKind.Rules -> Res.string.reference_kind_rules
    },
)

@Composable
internal fun FactLabel.label(): String = stringResource(
    when (this) {
        FactLabel.HitDie -> Res.string.fact_hit_die
        FactLabel.SavingThrows -> Res.string.fact_saving_throws
        FactLabel.SpellcastingAbility -> Res.string.fact_spellcasting_ability
        FactLabel.Speed -> Res.string.fact_speed
        FactLabel.Size -> Res.string.fact_size
        FactLabel.AbilityBonuses -> Res.string.fact_ability_bonuses
        FactLabel.Languages -> Res.string.fact_languages
        FactLabel.Category -> Res.string.fact_category
        FactLabel.Cost -> Res.string.fact_cost
        FactLabel.Weight -> Res.string.fact_weight
        FactLabel.WeaponType -> Res.string.fact_weapon_type
        FactLabel.Damage -> Res.string.fact_damage
        FactLabel.TwoHandedDamage -> Res.string.fact_two_handed_damage
        FactLabel.Range -> Res.string.fact_range
        FactLabel.ArmorClass -> Res.string.fact_armor_class
        FactLabel.Properties -> Res.string.fact_properties
    },
)

@Composable
internal fun SectionTitle.label(): String = stringResource(
    when (this) {
        SectionTitle.Description -> Res.string.section_description
        SectionTitle.Proficiencies -> Res.string.section_proficiencies
        SectionTitle.SkillChoices -> Res.string.section_skill_choices
        SectionTitle.StartingEquipment -> Res.string.section_starting_equipment
        SectionTitle.Subclasses -> Res.string.section_subclasses
        SectionTitle.Age -> Res.string.section_age
        SectionTitle.Alignment -> Res.string.section_alignment
        SectionTitle.SizeDetails -> Res.string.section_size_details
        SectionTitle.LanguageDetails -> Res.string.section_language_details
        SectionTitle.Traits -> Res.string.section_traits
        SectionTitle.Subraces -> Res.string.section_subraces
        SectionTitle.Contents -> Res.string.section_contents
        SectionTitle.SubRules -> Res.string.section_sub_rules
    },
)
