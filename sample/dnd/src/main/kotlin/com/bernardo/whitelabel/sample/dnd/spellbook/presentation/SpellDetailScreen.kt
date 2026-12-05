package com.bernardo.whitelabel.sample.dnd.spellbook.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppLazyColumn
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.ErrorState
import com.bernardo.whitelabel.core.ui.components.LoadingState
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.DataError
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.common.presentation.FavoriteToggle
import com.bernardo.whitelabel.sample.dnd.common.presentation.StatCard
import com.bernardo.whitelabel.sample.dnd.common.presentation.message
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.action_retry
import com.bernardo.whitelabel.sample.dnd.generated.resources.error_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_at_higher_levels
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_casting_time
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_classes
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_components
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_concentration
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_duration
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_material
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_range
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_ritual
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_subtitle
import com.bernardo.whitelabel.sample.dnd.generated.resources.spell_subtitle_cantrip
import com.bernardo.whitelabel.sample.dnd.spellbook.domain.Spell
import org.jetbrains.compose.resources.stringResource

/**
 * A spell's description. Stateless: state in, actions out.
 *
 * @param onBack shown as a back button when non-null (detail shown alone on compact windows).
 */
@Composable
fun SpellDetailScreen(
    state: SpellDetailUiState,
    onAction: (SpellDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val spell = (state as? SpellDetailUiState.Content)?.spell
    AppTopBarLayout(
        title = spell?.name.orEmpty(),
        subtitle = spell?.let { spellSubtitle(it) },
        navigationIcon = { BackNavigationIcon(onBack) },
        actions = {
            if (state is SpellDetailUiState.Content) {
                FavoriteToggle(
                    isFavorite = state.isFavorite,
                    onToggle = { onAction(SpellDetailAction.ToggleFavorite) },
                )
            }
        },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (state) {
                SpellDetailUiState.Loading -> LoadingState()
                is SpellDetailUiState.Error -> ErrorState(
                    title = stringResource(Res.string.error_title),
                    message = state.error.message(),
                    retryLabel = stringResource(Res.string.action_retry),
                    onRetry = { onAction(SpellDetailAction.Retry) },
                )
                is SpellDetailUiState.Content -> SpellBody(state.spell)
            }
        }
    }
}

@Composable
private fun spellSubtitle(spell: Spell): String =
    if (spell.level == 0) {
        stringResource(Res.string.spell_subtitle_cantrip, spell.school)
    } else {
        stringResource(Res.string.spell_subtitle, spell.level, spell.school.lowercase())
    }

@Composable
private fun SpellBody(spell: Spell, modifier: Modifier = Modifier) {
    // Content is centered and capped in width so it stays readable in a wide desktop window.
    val section = Modifier.contentMaxWidth().fillMaxWidth().padding(horizontal = 16.dp)
    AppLazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            FlowRow(
                modifier = section,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatCard(stringResource(Res.string.spell_casting_time), spell.castingTime)
                StatCard(stringResource(Res.string.spell_range), spell.range)
                StatCard(stringResource(Res.string.spell_components), spell.components.joinToString())
                StatCard(stringResource(Res.string.spell_duration), spell.duration)
            }
        }
        if (spell.concentration || spell.ritual) {
            item {
                FlowRow(modifier = section, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (spell.concentration) {
                        SuggestionChip(onClick = {}, label = { Text(stringResource(Res.string.spell_concentration)) })
                    }
                    if (spell.ritual) {
                        SuggestionChip(onClick = {}, label = { Text(stringResource(Res.string.spell_ritual)) })
                    }
                }
            }
        }
        if (spell.material != null) {
            item {
                Text(
                    text = stringResource(Res.string.spell_material, spell.material),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = section,
                )
            }
        }
        item { Paragraphs(spell.description, section) }
        if (spell.higherLevel.isNotEmpty()) {
            item { Section(stringResource(Res.string.spell_at_higher_levels), section) { Paragraphs(spell.higherLevel) } }
        }
        if (spell.classes.isNotEmpty()) {
            item {
                Section(stringResource(Res.string.spell_classes), section) {
                    Text(spell.classes.joinToString(), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun Section(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.heading(),
        )
        content()
    }
}

@Composable
private fun Paragraphs(paragraphs: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        paragraphs.forEach { Text(it, style = MaterialTheme.typography.bodyLarge) }
    }
}

@PreviewLightDark
@Composable
private fun SpellDetailScreenLoadingPreview() {
    PreviewTheme {
        Surface { SpellDetailScreen(state = SpellDetailUiState.Loading, onAction = {}, onBack = {}) }
    }
}

@PreviewLightDark
@Composable
private fun SpellDetailScreenContentPreview() {
    PreviewTheme {
        Surface { SpellDetailScreen(state = SpellDetailUiState.Content(PreviewSpells.fireball), onAction = {}, onBack = {}) }
    }
}

@PreviewLightDark
@Composable
private fun SpellDetailScreenErrorPreview() {
    PreviewTheme {
        Surface {
            SpellDetailScreen(state = SpellDetailUiState.Error(DataError.NotFound), onAction = {}, onBack = {})
        }
    }
}
