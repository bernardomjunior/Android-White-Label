package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import androidx.compose.runtime.Composable
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_blinded
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_charmed
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_deafened
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_exhaustion
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_frightened
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_grappled
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_incapacitated
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_invisible
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_paralyzed
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_petrified
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_poisoned
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_prone
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_restrained
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_stunned
import com.bernardo.whitelabel.sample.dnd.generated.resources.condition_unconscious
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import org.jetbrains.compose.resources.stringResource

/** The localized name of a condition. */
@Composable
internal fun CombatCondition.label(): String = stringResource(
    when (this) {
        CombatCondition.Blinded -> Res.string.condition_blinded
        CombatCondition.Charmed -> Res.string.condition_charmed
        CombatCondition.Deafened -> Res.string.condition_deafened
        CombatCondition.Exhaustion -> Res.string.condition_exhaustion
        CombatCondition.Frightened -> Res.string.condition_frightened
        CombatCondition.Grappled -> Res.string.condition_grappled
        CombatCondition.Incapacitated -> Res.string.condition_incapacitated
        CombatCondition.Invisible -> Res.string.condition_invisible
        CombatCondition.Paralyzed -> Res.string.condition_paralyzed
        CombatCondition.Petrified -> Res.string.condition_petrified
        CombatCondition.Poisoned -> Res.string.condition_poisoned
        CombatCondition.Prone -> Res.string.condition_prone
        CombatCondition.Restrained -> Res.string.condition_restrained
        CombatCondition.Stunned -> Res.string.condition_stunned
        CombatCondition.Unconscious -> Res.string.condition_unconscious
    },
)
