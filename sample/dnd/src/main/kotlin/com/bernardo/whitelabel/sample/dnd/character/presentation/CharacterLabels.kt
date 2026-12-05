package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.character.domain.EquipmentItem
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_manual
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_point_buy
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_standard
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_abilities
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_background
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_race
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_review
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_skills
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_equipment_item
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_acrobatics
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_animal_handling
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_arcana
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_athletics
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_deception
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_history
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_insight
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_intimidation
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_investigation
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_medicine
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_nature
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_perception
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_performance
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_persuasion
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_religion
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_sleight_of_hand
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_stealth
import com.bernardo.whitelabel.sample.dnd.generated.resources.skill_survival
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun Skill.label(): String = stringResource(
    when (this) {
        Skill.Acrobatics -> Res.string.skill_acrobatics
        Skill.AnimalHandling -> Res.string.skill_animal_handling
        Skill.Arcana -> Res.string.skill_arcana
        Skill.Athletics -> Res.string.skill_athletics
        Skill.Deception -> Res.string.skill_deception
        Skill.History -> Res.string.skill_history
        Skill.Insight -> Res.string.skill_insight
        Skill.Intimidation -> Res.string.skill_intimidation
        Skill.Investigation -> Res.string.skill_investigation
        Skill.Medicine -> Res.string.skill_medicine
        Skill.Nature -> Res.string.skill_nature
        Skill.Perception -> Res.string.skill_perception
        Skill.Performance -> Res.string.skill_performance
        Skill.Persuasion -> Res.string.skill_persuasion
        Skill.Religion -> Res.string.skill_religion
        Skill.SleightOfHand -> Res.string.skill_sleight_of_hand
        Skill.Stealth -> Res.string.skill_stealth
        Skill.Survival -> Res.string.skill_survival
    },
)

@Composable
internal fun ScoreMethod.label(): String = stringResource(
    when (this) {
        ScoreMethod.StandardArray -> Res.string.builder_method_standard
        ScoreMethod.PointBuy -> Res.string.builder_method_point_buy
        ScoreMethod.Manual -> Res.string.builder_method_manual
    },
)

@Composable
internal fun BuilderStep.label(): String = stringResource(
    when (this) {
        BuilderStep.Race -> Res.string.builder_step_race
        BuilderStep.Class -> Res.string.builder_step_class
        BuilderStep.Background -> Res.string.builder_step_background
        BuilderStep.Abilities -> Res.string.builder_step_abilities
        BuilderStep.Skills -> Res.string.builder_step_skills
        BuilderStep.Review -> Res.string.builder_step_review
    },
)

/** "Spellbook" for one item, "Arrow ×20" for more. */
@Composable
internal fun EquipmentItem.label(): String =
    if (quantity == 1) name else stringResource(Res.string.sheet_equipment_item, name, quantity)
