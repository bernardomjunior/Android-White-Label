package com.bernardo.whitelabel.sample.dnd.bestiary.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBar
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.Monster
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.MonsterTrait
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.abilityModifier
import com.bernardo.whitelabel.sample.dnd.bestiary.domain.formatChallengeRating
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_charisma
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_constitution
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_dexterity
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_intelligence
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_strength
import com.bernardo.whitelabel.sample.dnd.generated.resources.ability_wisdom
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_back
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_arrow_back
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_actions
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_armor_class
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_challenge
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_challenge_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_hit_points
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_hit_points_value
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_languages
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_legendary_actions
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_none
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_reactions
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_senses
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_speed
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_subtitle
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_subtitle_with_subtype
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_traits
import com.bernardo.whitelabel.sample.dnd.generated.resources.monster_unknown
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A monster's stat block. Stateless: state in, actions out.
 *
 * @param onBack shown as a back button when non-null (when the detail is shown alone on compact
 * windows; on wide windows the list stays visible and no back button is needed).
 */
@Composable
fun MonsterDetailScreen(
    state: MonsterDetailUiState,
    onAction: (MonsterDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = (state as? MonsterDetailUiState.Content)?.monster?.name.orEmpty(),
            subtitle = (state as? MonsterDetailUiState.Content)?.monster?.let { monsterSubtitle(it) },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                }
            },
        )
        Box(modifier = Modifier.weight(1f)) {
            when (state) {
                MonsterDetailUiState.Loading -> LoadingState()
                is MonsterDetailUiState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = state.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(MonsterDetailAction.Retry) },
                )
                is MonsterDetailUiState.Content -> StatBlock(state.monster)
            }
        }
    }
}

@Composable
private fun monsterSubtitle(monster: Monster): String =
    if (monster.subtype == null) {
        stringResource(Res.string.monster_subtitle, monster.size, monster.type, monster.alignment)
    } else {
        stringResource(
            Res.string.monster_subtitle_with_subtype,
            monster.size,
            monster.type,
            monster.subtype,
            monster.alignment,
        )
    }

@Composable
private fun StatBlock(monster: Monster, modifier: Modifier = Modifier) {
    // Content is centered and capped in width so it stays readable in a wide desktop window.
    val section = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { CoreStats(monster, section) }
        item { AbilityScoresRow(monster, section) }
        item { Details(monster, section) }
        traitSection(Res.string.monster_traits, monster.specialAbilities, section)
        traitSection(Res.string.monster_actions, monster.actions, section)
        traitSection(Res.string.monster_legendary_actions, monster.legendaryActions, section)
        traitSection(Res.string.monster_reactions, monster.reactions, section)
    }
}

@Composable
private fun CoreStats(monster: Monster, modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StatCard(
            label = stringResource(Res.string.monster_armor_class),
            value = monster.armorClass?.toString() ?: stringResource(Res.string.monster_unknown),
        )
        StatCard(
            label = stringResource(Res.string.monster_hit_points),
            value = stringResource(Res.string.monster_hit_points_value, monster.hitPoints, monster.hitDice),
        )
        StatCard(
            label = stringResource(Res.string.monster_speed),
            value = monster.speeds.joinToString { (mode, value) -> "${mode.readable()} $value" }
                .ifEmpty { stringResource(Res.string.monster_unknown) },
        )
        StatCard(
            label = stringResource(Res.string.monster_challenge),
            value = stringResource(
                Res.string.monster_challenge_value,
                formatChallengeRating(monster.challengeRating),
                monster.xp,
            ),
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleMediumEmphasized)
        }
    }
}

@Composable
private fun AbilityScoresRow(monster: Monster, modifier: Modifier = Modifier) {
    val labels = listOf(
        Res.string.ability_strength,
        Res.string.ability_dexterity,
        Res.string.ability_constitution,
        Res.string.ability_intelligence,
        Res.string.ability_wisdom,
        Res.string.ability_charisma,
    )
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        labels.zip(monster.abilityScores.all).forEach { (label, score) ->
            AbilityCell(
                label = stringResource(label),
                score = score,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AbilityCell(label: String, score: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            Text(formatModifier(abilityModifier(score)), style = MaterialTheme.typography.titleLargeEmphasized)
            Text(score.toString(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun Details(monster: Monster, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        DetailLine(
            label = stringResource(Res.string.monster_senses),
            value = monster.senses.joinToString { (sense, value) -> "${sense.readable()} $value" }
                .ifEmpty { stringResource(Res.string.monster_none) },
        )
        DetailLine(
            label = stringResource(Res.string.monster_languages),
            value = monster.languages.ifBlank { stringResource(Res.string.monster_none) },
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.traitSection(
    title: StringResource,
    traits: List<MonsterTrait>,
    modifier: Modifier,
) {
    if (traits.isEmpty()) return
    item(key = title.key) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = modifier,
        )
    }
    traits.forEachIndexed { position, trait ->
        item(key = "${title.key}-$position") {
            Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(trait.name, style = MaterialTheme.typography.titleSmall)
                Text(trait.description, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** API keys such as `passive_perception` as readable text: `passive perception`. */
private fun String.readable(): String = replace('_', ' ')

/** Ability modifier with an explicit sign: `+2`, `-1`, `+0`. */
internal fun formatModifier(modifier: Int): String = if (modifier >= 0) "+$modifier" else modifier.toString()

@PreviewLightDark
@Composable
private fun MonsterDetailScreenLoadingPreview() {
    PreviewTheme {
        Surface { MonsterDetailScreen(state = MonsterDetailUiState.Loading, onAction = {}, onBack = {}) }
    }
}

@PreviewLightDark
@Composable
private fun MonsterDetailScreenContentPreview() {
    PreviewTheme {
        Surface {
            MonsterDetailScreen(
                state = MonsterDetailUiState.Content(PreviewMonsters.goblin),
                onAction = {},
                onBack = {},
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MonsterDetailScreenErrorPreview() {
    PreviewTheme {
        Surface {
            MonsterDetailScreen(
                state = MonsterDetailUiState.Error(DataError.NotFound),
                onAction = {},
                onBack = {},
            )
        }
    }
}
