package com.bernardo.whitelabel.sample.dnd.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_appearance
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_dark
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_light
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_system
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_title
import org.jetbrains.compose.resources.stringResource

/** The settings screen. Stateless: state in, actions out. */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppTopBarLayout(title = stringResource(Res.string.settings_title), modifier = modifier) {
        // Centered and capped in width so it stays tidy in a wide desktop window.
        Column(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .contentMaxWidth()
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_appearance),
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(stringResource(Res.string.settings_theme), style = MaterialTheme.typography.titleMedium)
            ThemeModeChoice(
                selected = state.themeMode,
                onSelected = { onAction(SettingsAction.ThemeModeSelected(it)) },
            )
        }
    }
}

@Composable
private fun ThemeModeChoice(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val modes = ThemeMode.entries
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        modes.forEachIndexed { position, mode ->
            SegmentedButton(
                selected = mode == selected,
                onClick = { onSelected(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = position, count = modes.size),
            ) {
                Text(
                    stringResource(
                        when (mode) {
                            ThemeMode.System -> Res.string.settings_theme_system
                            ThemeMode.Light -> Res.string.settings_theme_light
                            ThemeMode.Dark -> Res.string.settings_theme_dark
                        },
                    ),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenSystemPreview() {
    PreviewTheme { Surface { SettingsScreen(state = SettingsUiState(), onAction = {}) } }
}

@PreviewLightDark
@Composable
private fun SettingsScreenDarkPreview() {
    PreviewTheme {
        Surface { SettingsScreen(state = SettingsUiState(themeMode = ThemeMode.Dark), onAction = {}) }
    }
}
