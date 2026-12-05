package com.bernardo.whitelabel.sample.dnd.tracker.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.AppScrollColumn
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.character.domain.Character
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.common.presentation.Monogram
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.encounter_dismiss
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_add
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_delete
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_active
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_ac
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_add_character
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_add_monster
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_amount
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_clear
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_close
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_conditions
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_damage
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_defeated
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_empty
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_end
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_heal
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_hp
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_initiative
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_initiative_unset
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_initiative_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_loading_monster
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_next
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_no_characters
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_pick_character
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_remove
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_roll
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_round
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_start
import com.bernardo.whitelabel.sample.dnd.generated.resources.tracker_title
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combat
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatCondition
import com.bernardo.whitelabel.sample.dnd.tracker.domain.Combatant
import com.bernardo.whitelabel.sample.dnd.tracker.domain.CombatantKind
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The combat tracker: the turn order, each creature's hit points and conditions, the round, and a
 * button for the next turn. Tapping a creature opens a dialog to deal damage or healing, set the
 * initiative, toggle conditions or remove it. Stateless apart from which dialog is open.
 *
 * @param onAddMonster opens the monster picker.
 * @param onBack closes the tracker; the arrow is hidden when null.
 */
@Composable
fun TrackerScreen(
    state: TrackerUiState,
    onAction: (TrackerAction) -> Unit,
    onAddMonster: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var editingId by remember { mutableStateOf<Int?>(null) }
    var pickingCharacter by remember { mutableStateOf(false) }
    val combat = state.combat

    AppTopBarLayout(
        title = stringResource(Res.string.tracker_title),
        subtitle = if (combat.started) stringResource(Res.string.tracker_round, combat.round) else null,
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (combat.combatants.isNotEmpty()) {
                IconButton(onClick = { onAction(TrackerAction.Clear) }) {
                    Icon(painterResource(Res.drawable.ic_delete), contentDescription = stringResource(Res.string.tracker_clear))
                }
            }
        },
        modifier = modifier,
    ) {
        if (!state.isLoaded) {
            LoadingState()
            return@AppTopBarLayout
        }
        AppLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { TurnControls(combat, onAction) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onAddMonster, modifier = Modifier.weight(1f)) {
                        Icon(painterResource(Res.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(Res.string.tracker_add_monster), modifier = Modifier.padding(start = 8.dp))
                    }
                    OutlinedButton(onClick = { pickingCharacter = true }, modifier = Modifier.weight(1f)) {
                        Icon(painterResource(Res.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(stringResource(Res.string.tracker_add_character), modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            state.error?.let { error ->
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            error.message(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onAction(TrackerAction.DismissError) }) {
                            Text(stringResource(Res.string.encounter_dismiss))
                        }
                    }
                }
            }
            if (combat.combatants.isEmpty() && state.loading.isEmpty()) {
                item {
                    Text(
                        stringResource(Res.string.tracker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(combat.order, key = { it.id }) { combatant ->
                CombatantCard(
                    combatant = combatant,
                    isActive = combatant.id == combat.activeId,
                    onClick = { editingId = combatant.id },
                )
            }
            items(state.loading) { name ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    Text(stringResource(Res.string.tracker_loading_monster, name))
                }
            }
        }
    }

    val editing = combat.combatants.firstOrNull { it.id == editingId }
    if (editing != null) {
        CombatantDialog(
            combatant = editing,
            onAction = onAction,
            onDismiss = { editingId = null },
        )
    }
    if (pickingCharacter) {
        CharacterPickerDialog(
            characters = state.characters,
            onPick = {
                onAction(TrackerAction.AddCharacter(it))
                pickingCharacter = false
            },
            onDismiss = { pickingCharacter = false },
        )
    }
}

@Composable
private fun TurnControls(combat: Combat, onAction: (TrackerAction) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (combat.started) {
            Button(onClick = { onAction(TrackerAction.NextTurn) }, modifier = Modifier.weight(1f)) {
                Text(stringResource(Res.string.tracker_next))
            }
            OutlinedButton(onClick = { onAction(TrackerAction.End) }) { Text(stringResource(Res.string.tracker_end)) }
        } else {
            Button(
                onClick = { onAction(TrackerAction.Start) },
                enabled = combat.combatants.isNotEmpty(),
                modifier = Modifier.weight(1f),
            ) { Text(stringResource(Res.string.tracker_start)) }
        }
        if (combat.combatants.any { it.initiative == null }) {
            FilledTonalButton(onClick = { onAction(TrackerAction.RollInitiatives) }) {
                Text(stringResource(Res.string.tracker_roll))
            }
        }
    }
}

@Composable
private fun CombatantCard(combatant: Combatant, isActive: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) colors.primaryContainer else colors.surfaceContainer,
            contentColor = if (isActive) colors.onPrimaryContainer else colors.onSurface,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            val initiative = combatant.initiative?.toString() ?: stringResource(Res.string.tracker_initiative_unset)
            Monogram(
                initiative,
                description = stringResource(Res.string.tracker_initiative_value, initiative),
            )
            Column(modifier = Modifier.weight(1f)) {
                if (isActive) {
                    Text(
                        stringResource(Res.string.tracker_active),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                    )
                }
                Text(
                    combatant.name,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (combatant.isDefeated) TextDecoration.LineThrough else null,
                )
                val hp = stringResource(Res.string.tracker_hp, combatant.hitPoints, combatant.maxHitPoints)
                val info = combatant.armorClass?.let {
                    stringResource(Res.string.tracker_info, hp, stringResource(Res.string.tracker_ac, it))
                } ?: hp
                Text(info, style = MaterialTheme.typography.bodyMedium)
                val tags = buildList {
                    if (combatant.isDefeated) add(stringResource(Res.string.tracker_defeated))
                    combatant.conditions.sorted().forEach { add(it.label()) }
                }
                if (tags.isNotEmpty()) {
                    Text(
                        tags.joinToString(" · "),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isActive) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CombatantDialog(
    combatant: Combatant,
    onAction: (TrackerAction) -> Unit,
    onDismiss: () -> Unit,
) {
    var amount by remember(combatant.id) { mutableStateOf("") }
    var initiative by remember(combatant.id) { mutableStateOf(combatant.initiative?.toString().orEmpty()) }
    val value = amount.toIntOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(combatant.name) },
        text = {
            // Scrolls: on a short window, or above a touch keyboard, not everything fits.
            AppScrollColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(Res.string.tracker_hp, combatant.hitPoints, combatant.maxHitPoints),
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { text -> amount = text.filter { it.isDigit() }.take(4) },
                    label = { Text(stringResource(Res.string.tracker_amount)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        enabled = value != null,
                        onClick = {
                            value?.let { onAction(TrackerAction.Damage(combatant.id, it)) }
                            amount = ""
                        },
                    ) { Text(stringResource(Res.string.tracker_damage)) }
                    FilledTonalButton(
                        enabled = value != null,
                        onClick = {
                            value?.let { onAction(TrackerAction.Heal(combatant.id, it)) }
                            amount = ""
                        },
                    ) { Text(stringResource(Res.string.tracker_heal)) }
                }
                OutlinedTextField(
                    value = initiative,
                    onValueChange = { text ->
                        val cleaned = text.filterIndexed { index, c -> c.isDigit() || (index == 0 && c == '-') }.take(4)
                        initiative = cleaned
                        // A lone "-" is a number being typed: wait for the digits.
                        if (cleaned.isEmpty() || cleaned.toIntOrNull() != null) {
                            onAction(TrackerAction.SetInitiative(combatant.id, cleaned.toIntOrNull()))
                        }
                    },
                    label = { Text(stringResource(Res.string.tracker_initiative)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    stringResource(Res.string.tracker_conditions),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.heading(),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CombatCondition.entries.forEach { condition ->
                        FilterChip(
                            selected = condition in combatant.conditions,
                            onClick = { onAction(TrackerAction.ToggleCondition(combatant.id, condition)) },
                            label = { Text(condition.label()) },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.tracker_close)) } },
        dismissButton = {
            TextButton(
                onClick = {
                    onAction(TrackerAction.Remove(combatant.id))
                    onDismiss()
                },
            ) { Text(stringResource(Res.string.tracker_remove), color = MaterialTheme.colorScheme.error) }
        },
    )
}

@Composable
private fun CharacterPickerDialog(
    characters: List<Character>,
    onPick: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.tracker_pick_character)) },
        text = {
            if (characters.isEmpty()) {
                Text(stringResource(Res.string.tracker_no_characters))
            } else {
                AppScrollColumn {
                    characters.forEach { character ->
                        TextButton(onClick = { onPick(character.id) }, modifier = Modifier.fillMaxWidth()) {
                            Text(character.name, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(Res.string.tracker_close)) } },
    )
}

private fun sampleCombat(): Combat {
    var combat = Combat()
    combat = combat.add(Combatant(0, "Elara", CombatantKind.Character, 9, 9, 17, 2, 12))
    combat = combat.add(Combatant(0, "Goblin 1", CombatantKind.Monster, 7, 3, 14, 2, 15))
    combat = combat.add(Combatant(0, "Goblin 2", CombatantKind.Monster, 7, 0, 9, 2, 15))
    combat = combat.add(Combatant(0, "Ogre", CombatantKind.Monster, 59, 59, null, -1, 11))
    return combat.toggleCondition(2, CombatCondition.Poisoned).toggleCondition(2, CombatCondition.Prone)
}

@PreviewLightDark
@Composable
private fun TrackerScreenEmptyPreview() {
    PreviewTheme {
        Surface {
            TrackerScreen(TrackerUiState(isLoaded = true), onAction = {}, onAddMonster = {}, onBack = {})
        }
    }
}

@PreviewLightDark
@Composable
private fun TrackerScreenRunningPreview() {
    PreviewTheme {
        Surface {
            TrackerScreen(
                TrackerUiState(isLoaded = true, combat = sampleCombat().start()),
                onAction = {},
                onAddMonster = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TrackerScreenNotStartedPreview() {
    PreviewTheme {
        Surface {
            TrackerScreen(
                TrackerUiState(
                    isLoaded = true,
                    combat = sampleCombat(),
                    loading = listOf("Wolf"),
                    error = DataError.Network,
                ),
                onAction = {},
                onAddMonster = {},
                onBack = null,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TrackerScreenLoadingPreview() {
    PreviewTheme {
        Surface { TrackerScreen(TrackerUiState(), onAction = {}, onAddMonster = {}, onBack = {}) }
    }
}
