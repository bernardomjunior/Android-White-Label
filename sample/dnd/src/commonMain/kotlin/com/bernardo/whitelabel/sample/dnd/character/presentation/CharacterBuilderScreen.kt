package com.bernardo.whitelabel.sample.dnd.character.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppDropdownMenu
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.pageListItemColors
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.components.horizontalMouseDragScroll
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.character.domain.AbilityScoreRules
import com.bernardo.whitelabel.sample.dnd.character.domain.BackgroundOption
import com.bernardo.whitelabel.sample.dnd.character.domain.ClassOption
import com.bernardo.whitelabel.sample.dnd.character.domain.RaceOption
import com.bernardo.whitelabel.sample.dnd.character.domain.ScoreMethod
import com.bernardo.whitelabel.sample.dnd.character.domain.Skill
import com.bernardo.whitelabel.sample.dnd.character.domain.SkillRules
import com.bernardo.whitelabel.sample.dnd.common.domain.Ability
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.formatModifier
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.common.presentation.shortLabel
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_background_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_choose_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_class_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_loading_details
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_lower
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_help_manual
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_help_point_buy
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_method_help_standard
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_name_label
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_no_bonuses
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_no_skills
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_points_left
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_race_info
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_racial_bonus
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_raise
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_save
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_skills_chosen
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_skills_from_background
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_skills_from_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_chip
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_chip_choice
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_step_done
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.builder_total
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_add
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_arrow_drop_down
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_check
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_remove
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The character builder: race, class, background, ability scores, skills, then a review with the
 * name and the finished sheet. Stateless: state in, actions out.
 *
 * @param onClose shown as a back button when non-null (builder shown alone on compact windows).
 */
@Composable
fun CharacterBuilderScreen(
    state: CharacterBuilderUiState,
    onAction: (CharacterBuilderAction) -> Unit,
    modifier: Modifier = Modifier,
    onClose: (() -> Unit)? = null,
) {
    val steps = BuilderStep.entries
    AppTopBarLayout(
        title = stringResource(Res.string.builder_title),
        subtitle = stringResource(Res.string.builder_step, state.step.ordinal + 1, steps.size, state.step.label()),
        navigationIcon = { BackNavigationIcon(onClose) },
        modifier = modifier,
    ) {
        StepList(state, onAction, modifier = Modifier.padding(vertical = 4.dp))
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val retry = { onAction(CharacterBuilderAction.Retry) }
            when (state.step) {
                BuilderStep.Race -> OptionStep(
                    list = state.races,
                    details = state.raceDetails,
                    selectedIndex = state.selectedRace,
                    onPick = { onAction(CharacterBuilderAction.RacePicked(it)) },
                    onRetry = retry,
                    info = { race -> raceInfo(race) },
                )
                BuilderStep.Class -> OptionStep(
                    list = state.classes,
                    details = state.classDetails,
                    selectedIndex = state.selectedClass,
                    onPick = { onAction(CharacterBuilderAction.ClassPicked(it)) },
                    onRetry = retry,
                    info = { characterClass -> classInfo(characterClass) },
                )
                BuilderStep.Background -> OptionStep(
                    list = state.backgrounds,
                    details = state.backgroundDetails,
                    selectedIndex = state.selectedBackground,
                    onPick = { onAction(CharacterBuilderAction.BackgroundPicked(it)) },
                    onRetry = retry,
                    info = { background -> backgroundInfo(background) },
                )
                BuilderStep.Abilities -> AbilitiesStep(state, onAction)
                BuilderStep.Skills -> SkillsStep(state, onAction)
                BuilderStep.Review -> ReviewStep(state, onAction)
            }
            if (state.step == BuilderStep.Review) {
                SaveButton(
                    enabled = state.canSave,
                    onClick = { onAction(CharacterBuilderAction.Save) },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
                )
            }
        }
    }
}

/**
 * The floating save button. A floating action button has no disabled state, so while the character
 * cannot be saved it is greyed out, marked as disabled for screen readers and ignores clicks.
 */
@Composable
private fun SaveButton(enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (enabled) colors.onPrimaryContainer else colors.onSurface.copy(alpha = 0.38f)
    ExtendedFloatingActionButton(
        onClick = { if (enabled) onClick() },
        icon = { Icon(painterResource(Res.drawable.ic_check), contentDescription = null) },
        text = { Text(stringResource(Res.string.builder_save)) },
        containerColor = if (enabled) colors.primaryContainer else colors.surfaceContainerHighest,
        contentColor = contentColor,
        modifier = modifier.semantics { if (!enabled) disabled() },
    )
}

/**
 * All the builder's steps as a row of chips, the current one selected. A chip is enabled once every
 * step before it is complete, and a completed choice shows in its chip ("2. Class: Wizard"). The row
 * scrolls itself so the current step is its first chip, when the row is long enough to allow it.
 */
@Composable
private fun StepList(
    state: CharacterBuilderUiState,
    onAction: (CharacterBuilderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.step) {
        // Current step first in the row. Near the end the row cannot scroll that far, so the last
        // steps stay at the end (the list stops at its last item).
        listState.animateScrollToItem(state.step.ordinal)
    }
    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth().horizontalMouseDragScroll(listState),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(BuilderStep.entries, key = { it.name }) { step ->
            val number = step.ordinal + 1
            val choice = when (step) {
                BuilderStep.Race -> state.race.valueOrNull()?.option?.name
                BuilderStep.Class -> state.characterClass.valueOrNull()?.option?.name
                BuilderStep.Background -> state.background.valueOrNull()?.option?.name
                else -> null
            }
            val complete = state.isComplete(step)
            FilterChip(
                selected = step == state.step,
                enabled = state.isReachable(step),
                onClick = { onAction(CharacterBuilderAction.StepSelected(step)) },
                label = {
                    Text(
                        if (choice == null) {
                            stringResource(Res.string.builder_step_chip, number, step.label())
                        } else {
                            stringResource(Res.string.builder_step_chip_choice, number, step.label(), choice)
                        },
                    )
                },
                leadingIcon = if (complete) {
                    { Icon(painterResource(Res.drawable.ic_check), contentDescription = stringResource(Res.string.builder_step_done)) }
                } else {
                    null
                },
            )
        }
    }
}

/**
 * A list to pick one option from. Every row shows its details once they load; if they failed, the
 * picked row offers a retry (the others stay quiet so an offline list is not full of errors).
 */
@Composable
private fun <T> OptionStep(
    list: OptionList,
    details: Map<String, Picked<T>>,
    selectedIndex: String?,
    onPick: (String) -> Unit,
    onRetry: () -> Unit,
    info: @Composable (T) -> String,
    modifier: Modifier = Modifier,
) {
    when (list) {
        OptionList.Loading -> LoadingState(modifier)
        is OptionList.Failed -> ErrorState(
            title = stringResource(Res.string.error_title),
            message = list.error.message(),
            retryLabel = stringResource(Res.string.action_retry),
            onRetry = onRetry,
            modifier = modifier,
        )
        is OptionList.Ready -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(list.options, key = { it.index }) { option ->
                val selected = option.index == selectedIndex
                val optionDetails = details[option.index] ?: Picked.Loading(option.index)
                val showDetails = optionDetails !is Picked.Failed || selected
                ListItem(
                    colors = pageListItemColors(),
                    selected = selected,
                    onClick = { onPick(option.index) },
                    modifier = Modifier.fillMaxWidth(),
                    supportingContent = if (showDetails) {
                        { PickedDetails(optionDetails, onRetry, info) }
                    } else {
                        null
                    },
                ) {
                    Text(option.name, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun <T> PickedDetails(picked: Picked<T>, onRetry: () -> Unit, info: @Composable (T) -> String) {
    when (picked) {
        Picked.None -> Unit
        is Picked.Loading -> Text(stringResource(Res.string.builder_loading_details))
        is Picked.Ready -> Text(info(picked.value))
        is Picked.Failed -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(picked.error.message(), modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.action_retry)) }
        }
    }
}

@Composable
private fun raceInfo(race: RaceOption): String {
    val bonuses = Ability.entries.mapNotNull { ability ->
        race.abilityBonuses[ability]?.let { "${ability.shortLabel()} ${formatModifier(it)}" }
    }
    val bonusText = if (bonuses.isEmpty()) stringResource(Res.string.builder_no_bonuses) else bonuses.joinToString(", ")
    return stringResource(Res.string.builder_race_info, race.speed, bonusText)
}

@Composable
private fun classInfo(characterClass: ClassOption): String {
    val saves = Ability.entries.filter { it in characterClass.savingThrows }.map { it.shortLabel() }
    return stringResource(Res.string.builder_class_info, characterClass.hitDie, saves.joinToString(", "))
}

@Composable
private fun backgroundInfo(background: BackgroundOption): String {
    val skills = Skill.entries.filter { it in background.skills }.map { it.label() }
    return stringResource(Res.string.builder_background_info, skills.joinToString(", "))
}

/** Centered, width-capped, scrolling column for the form steps. */
@Composable
private fun FormColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) { content() }
    }
}

@Composable
private fun AbilitiesStep(state: CharacterBuilderUiState, onAction: (CharacterBuilderAction) -> Unit) {
    val bonuses = state.race.valueOrNull()?.abilityBonuses.orEmpty()
    FormColumn {
        val methods = ScoreMethod.entries
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            methods.forEachIndexed { position, method ->
                SegmentedButton(
                    selected = method == state.method,
                    onClick = { onAction(CharacterBuilderAction.MethodSelected(method)) },
                    shape = SegmentedButtonDefaults.itemShape(index = position, count = methods.size),
                ) { Text(method.label()) }
            }
        }
        Text(
            text = stringResource(
                when (state.method) {
                    ScoreMethod.StandardArray -> Res.string.builder_method_help_standard
                    ScoreMethod.PointBuy -> Res.string.builder_method_help_point_buy
                    ScoreMethod.Manual -> Res.string.builder_method_help_manual
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        state.pointsLeft?.let { left ->
            Text(
                stringResource(Res.string.builder_points_left, left, AbilityScoreRules.POINT_BUY_BUDGET),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Ability.entries.forEach { ability ->
            AbilityRow(
                ability = ability,
                state = state,
                bonus = bonuses[ability] ?: 0,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun AbilityRow(
    ability: Ability,
    state: CharacterBuilderUiState,
    bonus: Int,
    onAction: (CharacterBuilderAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val base = state.scores[ability] ?: 0
    val label = ability.shortLabel()
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(56.dp))
        if (state.method == ScoreMethod.StandardArray) {
            StandardValuePicker(ability, label, state.scores, onAction)
        } else {
            FilledTonalIconButton(
                onClick = { onAction(CharacterBuilderAction.ScoreChanged(ability, -1)) },
                enabled = AbilityScoreRules.canLower(state.method, state.scores, ability),
            ) { Icon(painterResource(Res.drawable.ic_remove), contentDescription = stringResource(Res.string.builder_lower, label)) }
            Text(
                base.toString(),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.widthIn(min = 40.dp).padding(horizontal = 8.dp),
            )
            FilledTonalIconButton(
                onClick = { onAction(CharacterBuilderAction.ScoreChanged(ability, +1)) },
                enabled = AbilityScoreRules.canRaise(state.method, state.scores, ability),
            ) { Icon(painterResource(Res.drawable.ic_add), contentDescription = stringResource(Res.string.builder_raise, label)) }
        }
        Spacer(Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End) {
            val total = base + bonus
            Text(
                stringResource(Res.string.builder_total, total, formatModifier(abilityModifier(total))),
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            if (bonus != 0) {
                Text(
                    stringResource(Res.string.builder_racial_bonus, formatModifier(bonus)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Standard array: a button with the current value; its menu lists every value and who holds it. */
@Composable
private fun StandardValuePicker(
    ability: Ability,
    label: String,
    scores: Map<Ability, Int>,
    onAction: (CharacterBuilderAction) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text((scores[ability] ?: 0).toString(), style = MaterialTheme.typography.titleMedium)
            Icon(
                painterResource(Res.drawable.ic_arrow_drop_down),
                contentDescription = stringResource(Res.string.builder_choose_value, label),
            )
        }
        AppDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AbilityScoreRules.standardArray.forEach { value ->
                val holder = scores.entries.firstOrNull { it.value == value }?.key
                DropdownMenuItem(
                    text = { Text(if (holder == null) "$value" else "$value · ${holder.shortLabel()}") },
                    onClick = {
                        expanded = false
                        onAction(CharacterBuilderAction.ScoreAssigned(ability, value))
                    },
                )
            }
        }
    }
}

@Composable
private fun SkillsStep(state: CharacterBuilderUiState, onAction: (CharacterBuilderAction) -> Unit) {
    val characterClass = state.characterClass.valueOrNull() ?: return
    val background = state.background.valueOrNull()
    val choosable = SkillRules.choosable(characterClass, background)
    val required = state.skillsRequired
    FormColumn {
        if (background != null && background.skills.isNotEmpty()) {
            Text(stringResource(Res.string.builder_skills_from_background), style = MaterialTheme.typography.titleMedium)
            Skill.entries.filter { it in background.skills }.forEach { skill ->
                SkillCheckRow(skill, checked = true, enabled = false, onToggle = {})
            }
        }
        if (required == 0) {
            Text(stringResource(Res.string.builder_no_skills), style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(
                pluralStringResource(Res.plurals.builder_skills_from_class, required, required),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                stringResource(Res.string.builder_skills_chosen, state.skills.size, required),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            choosable.forEach { skill ->
                val checked = skill in state.skills
                SkillCheckRow(
                    skill = skill,
                    checked = checked,
                    enabled = checked || state.skills.size < required,
                    onToggle = { onAction(CharacterBuilderAction.SkillToggled(skill)) },
                )
            }
        }
    }
}

@Composable
private fun SkillCheckRow(skill: Skill, checked: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The row handles the click, so the box itself is not clickable (one target for screen readers).
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Text(
            "${skill.label()} (${skill.ability.shortLabel()})",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
        )
    }
}

@Composable
private fun ReviewStep(state: CharacterBuilderUiState, onAction: (CharacterBuilderAction) -> Unit) {
    val preview = state.preview
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        // Room at the bottom so the end of the sheet is not hidden under the save button.
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "name") {
            OutlinedTextField(
                value = state.name,
                onValueChange = { onAction(CharacterBuilderAction.NameChanged(it)) },
                label = { Text(stringResource(Res.string.builder_name_label)) },
                singleLine = true,
                modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp),
            )
        }
        if (preview != null) {
            item(key = "subtitle") {
                Text(
                    subtitleOf(preview),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp),
                )
            }
            characterSheet(preview)
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenLoadingPreview() {
    PreviewTheme { Surface { CharacterBuilderScreen(CharacterBuilderUiState(), onAction = {}, onClose = {}) } }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenRacePickedPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = CharacterBuilderUiState(
                    races = OptionList.Ready(PreviewCharacters.races),
                    raceDetails = PreviewCharacters.raceDetails,
                    selectedRace = "elf",
                ),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenErrorPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = CharacterBuilderUiState(
                    step = BuilderStep.Class,
                    classes = OptionList.Failed(DataError.Network),
                ),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenPointBuyPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = PreviewCharacters.completeBuilder.copy(
                    step = BuilderStep.Abilities,
                    method = ScoreMethod.PointBuy,
                    scores = AbilityScoreRules.initialScores(ScoreMethod.PointBuy) + (Ability.Intelligence to 15),
                ),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenSkillsPreview() {
    PreviewTheme {
        Surface {
            CharacterBuilderScreen(
                state = PreviewCharacters.completeBuilder.copy(step = BuilderStep.Skills, skills = setOf(Skill.Arcana)),
                onAction = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CharacterBuilderScreenReviewPreview() {
    PreviewTheme { Surface { CharacterBuilderScreen(PreviewCharacters.completeBuilder, onAction = {}) } }
}
