package com.bernardo.whitelabel.sample.dnd.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bernardo.whitelabel.core.ui.components.AppTopBarLayout
import com.bernardo.whitelabel.core.ui.components.AppScrollColumn
import com.bernardo.whitelabel.core.ui.components.contentMaxWidth
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.dnd.common.presentation.BackNavigationIcon
import com.bernardo.whitelabel.sample.dnd.common.presentation.heading
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_appearance
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_changed
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_dark
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_dark_description
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_light
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_light_description
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_system
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_theme_system_description
import com.bernardo.whitelabel.sample.dnd.generated.resources.settings_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/**
 * The settings screen. Stateless apart from the snackbar: state in, actions out. Choosing a theme
 * shows a snackbar that confirms the change.
 *
 * @param onBack shown as a back button when non-null.
 */
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    AppTopBarLayout(
        title = stringResource(Res.string.settings_title),
        navigationIcon = { BackNavigationIcon(onBack) },
        modifier = modifier,
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Centered and capped in width so it stays tidy in a wide desktop window; the scrollbar
            // stays at the edge of the window.
            AppScrollColumn(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    modifier = Modifier.contentMaxWidth().fillMaxWidth().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.settings_appearance),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.heading(),
                    )
                    Text(stringResource(Res.string.settings_theme), style = MaterialTheme.typography.titleMedium)
                    ThemeModeChoice(
                        selected = state.themeMode,
                        onSelected = { mode ->
                            onAction(SettingsAction.ThemeModeSelected(mode))
                            scope.launch {
                                // The previous message goes away at once, so quick changes do not queue up.
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    getString(Res.string.settings_theme_changed, getString(mode.labelRes())),
                                )
                            }
                        },
                    )
                }
            }
            SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp))
        }
    }
}

/**
 * One radio button per theme, one below the other. Exactly one is selected: choosing another moves
 * the choice to it, and choosing the one that is already selected does nothing. The whole row,
 * with its description, is the tap target.
 */
@Composable
private fun ThemeModeChoice(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ThemeMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        // The theme that is already chosen changes nothing, so it says nothing.
                        onClick = { if (!isSelected) onSelected(mode) },
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // The row handles the click, so the radio button itself is not clickable (one target for screen readers).
                RadioButton(selected = isSelected, onClick = null)
                Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                    Text(text = stringResource(mode.labelRes()), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = stringResource(mode.descriptionRes()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun ThemeMode.labelRes(): StringResource = when (this) {
    ThemeMode.System -> Res.string.settings_theme_system
    ThemeMode.Light -> Res.string.settings_theme_light
    ThemeMode.Dark -> Res.string.settings_theme_dark
}

private fun ThemeMode.descriptionRes(): StringResource = when (this) {
    ThemeMode.System -> Res.string.settings_theme_system_description
    ThemeMode.Light -> Res.string.settings_theme_light_description
    ThemeMode.Dark -> Res.string.settings_theme_dark_description
}

@PreviewLightDark
@Composable
private fun SettingsScreenSystemPreview() {
    PreviewTheme { Surface(modifier = Modifier.fillMaxSize()) { SettingsScreen(state = SettingsUiState(), onAction = {}) } }
}

@PreviewLightDark
@Composable
private fun SettingsScreenDarkPreview() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            SettingsScreen(state = SettingsUiState(themeMode = ThemeMode.Dark), onAction = {}, onBack = {})
        }
    }
}
