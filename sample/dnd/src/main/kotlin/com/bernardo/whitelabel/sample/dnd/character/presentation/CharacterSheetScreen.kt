package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.common.presentation.StatCard
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.shortLabel
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_cancel
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_delete
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_delete
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_delete_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_delete_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_missing_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_missing_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.character_subtitle
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_delete
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_abilities
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_armor_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_equipment
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_equipment_choices
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_hit_points
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_initiative
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_passive_perception
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_proficiency
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_proficient
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_save
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_skills
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_speed
import com.bernardo.whitelabel.sample.dnd.generated.resources.sheet_speed_value
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A saved character's sheet, with a delete action (asks first). Stateless apart from the open
 * dialog: state in, actions out.
 *
 * @param onBack shown as a back button when non-null (detail shown alone on compact windows).
 */
@Composable
fun CharacterSheetScreen(
    state: CharacterSheetUiState,
    onAction: (CharacterSheetAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val character = (state as? CharacterSheetUiState.Content)?.character
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    AppTopBarLayout(
        title = character?.name.orEmpty(),
        subtitle = character?.let { subtitleOf(it) },
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (character != null) {
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(painterResource(Res.drawable.ic_delete), contentDescription = stringResource(Res.string.character_delete))
                }
            }
        },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state) {
                CharacterSheetUiState.Loading -> LoadingState()
                CharacterSheetUiState.Missing -> EmptyState(
                    title = stringResource(Res.string.character_missing_title),
                    message = stringResource(Res.string.character_missing_message),
                )
                is CharacterSheetUiState.Content -> AppLazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    characterSheet(state.character)
                }
            }
        }
    }
    if (confirmDelete && character != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(Res.string.character_delete_title, character.name)) },
            text = { Text(stringResource(Res.string.character_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onAction(CharacterSheetAction.Delete)
                    },
                ) { Text(stringResource(Res.string.action_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(Res.string.action_cancel)) }
            },
        )
    }
}

/** "Level 1 Elf Wizard · Acolyte". */
@Composable
internal fun subtitleOf(character: Character): String = stringResource(
    Res.string.character_subtitle,
    character.level,
    character.race.name,
    character.characterClass.name,
    character.background.name,
)

/**
 * The sheet's sections as lazy items: core numbers, abilities with saves, skills and equipment.
 * Shared by the sheet screen and the builder's review step. Content is centered and capped in
 * width so it stays readable in a wide desktop window.
 */
internal fun LazyListScope.characterSheet(character: Character) {
    val section = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp)
    item(key = "core") {
        FlowRow(
            modifier = section,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatCard(stringResource(Res.string.sheet_hit_points), character.maxHitPoints.toString())
            StatCard(stringResource(Res.string.sheet_armor_class), character.armorClass.toString())
            StatCard(stringResource(Res.string.sheet_speed), stringResource(Res.string.sheet_speed_value, character.speed))
            StatCard(stringResource(Res.string.sheet_initiative), formatModifier(character.initiative))
            StatCard(stringResource(Res.string.sheet_proficiency), formatModifier(character.proficiencyBonus))
            StatCard(stringResource(Res.string.sheet_passive_perception), character.passivePerception.toString())
        }
    }
    item(key = "abilities") {
        Column(modifier = section, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(stringResource(Res.string.sheet_abilities))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Ability.entries.forEach { ability -> AbilityCard(character, ability) }
            }
        }
    }
    item(key = "skills") {
        Column(modifier = section, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SectionTitle(stringResource(Res.string.sheet_skills))
            Skill.entries.forEach { skill -> SkillRow(skill, character.skillBonus(skill), proficient = skill in character.skills) }
        }
    }
    if (character.equipment.isNotEmpty() || character.equipmentChoices.isNotEmpty()) {
        item(key = "equipment") {
            Column(modifier = section, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle(stringResource(Res.string.sheet_equipment))
                character.equipment.forEach { Text("• ${it.label()}", style = MaterialTheme.typography.bodyLarge) }
                if (character.equipmentChoices.isNotEmpty()) {
                    Text(
                        stringResource(Res.string.sheet_equipment_choices),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    character.equipmentChoices.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.heading(),
    )
}

/** Score, modifier and saving throw of one ability. Saving throws with proficiency are highlighted. */
@Composable
private fun AbilityCard(character: Character, ability: Ability, modifier: Modifier = Modifier) {
    val proficientSave = ability in character.savingThrows
    Surface(
        modifier = modifier.widthIn(min = 96.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(ability.shortLabel(), style = MaterialTheme.typography.labelLarge)
            Text(formatModifier(character.modifier(ability)), style = MaterialTheme.typography.headlineSmallEmphasized)
            Text(character.score(ability).toString(), style = MaterialTheme.typography.bodyMedium)
            Text(
                text = stringResource(Res.string.sheet_save, formatModifier(character.savingThrow(ability))),
                style = MaterialTheme.typography.labelMedium,
                color = if (proficientSave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (proficientSave) FontWeight.Bold else null,
            )
        }
    }
}

@Composable
private fun SkillRow(skill: Skill, bonus: Int, proficient: Boolean, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = formatModifier(bonus),
            style = MaterialTheme.typography.titleSmall,
            color = if (proficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 32.dp),
        )
        Text(
            text = "${skill.label()} (${skill.ability.shortLabel()})",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (proficient) FontWeight.Bold else null,
            modifier = Modifier.weight(1f),
        )
        if (proficient) {
            Text(
                stringResource(Res.string.sheet_proficient),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterSheetScreenLoadingPreview() {
    PreviewTheme { Surface { CharacterSheetScreen(CharacterSheetUiState.Loading, onAction = {}, onBack = {}) } }
}

@PreviewLightDark
@Composable
private fun CharacterSheetScreenContentPreview() {
    PreviewTheme {
        Surface {
            CharacterSheetScreen(CharacterSheetUiState.Content(PreviewCharacters.elara), onAction = {}, onBack = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterSheetScreenMissingPreview() {
    PreviewTheme { Surface { CharacterSheetScreen(CharacterSheetUiState.Missing, onAction = {}) } }
}
