package com.bernardo.whitelabel.sample.dnd

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.brand.BrandFeatures
import com.bernardo.whitelabel.core.ui.adaptive.AppDestination
import com.bernardo.whitelabel.core.ui.adaptive.AppScaffold
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.theme.BrandTheme
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryRoute
import com.bernardo.whitelabel.sample.dnd.common.domain.ThemeMode
import com.bernardo.whitelabel.sample.dnd.common.presentation.OfflineBanner
import com.bernardo.whitelabel.sample.dnd.favorites.presentation.FavoritesRoute
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_select_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_bestiary
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_favorites
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_reference
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_settings
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_spellbook
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_bestiary
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_reference
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_settings
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_spellbook
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_star
import com.bernardo.whitelabel.sample.dnd.reference.presentation.ReferenceRoute
import com.bernardo.whitelabel.sample.dnd.settings.presentation.SettingsRoute
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellbookRoute
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

private const val BESTIARY = "bestiary"
private const val SPELLBOOK = "spellbook"
private const val REFERENCE = "reference"
private const val FAVORITES = "favorites"
private const val SETTINGS = "settings"

/**
 * Entry composable of the D&D sample app, the only one `:shared` calls. It reads the brand from
 * Koin, applies the theme (brand colors, and light or dark as the user chose) and shows the
 * adaptive shell with the destinations the brand enables. Koin must be started first.
 */
@Composable
fun DndApp(modifier: Modifier = Modifier) {
    val brand: BrandConfig = koinInject()
    val appViewModel = koinViewModel<AppViewModel>()
    val themeMode by appViewModel.themeMode.collectAsState()
    val isOffline by appViewModel.isOffline.collectAsState()
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    BrandTheme(brand, darkTheme = darkTheme) {
        DndShell(features = brand.features, isOffline = isOffline, modifier = modifier) { destination ->
            when (destination) {
                BESTIARY -> BestiaryRoute()
                SPELLBOOK -> SpellbookRoute()
                REFERENCE -> ReferenceRoute()
                FAVORITES -> FavoritesRoute()
                SETTINGS -> SettingsRoute()
            }
        }
    }
}

/**
 * The adaptive shell with the top-level destinations the brand's [features] enable. Only the
 * selected destination is local state; [destinationContent] draws the selected one, so previews
 * can pass placeholders.
 */
@Composable
internal fun DndShell(
    features: BrandFeatures,
    isOffline: Boolean,
    modifier: Modifier = Modifier,
    destinationContent: @Composable (key: String) -> Unit,
) {
    val destinations = buildList {
        if (features.bestiary) {
            add(
                AppDestination(
                    key = BESTIARY,
                    label = stringResource(Res.string.destination_bestiary),
                    icon = { Icon(painterResource(Res.drawable.ic_bestiary), contentDescription = null) },
                ),
            )
        }
        if (features.spellbook) {
            add(
                AppDestination(
                    key = SPELLBOOK,
                    label = stringResource(Res.string.destination_spellbook),
                    icon = { Icon(painterResource(Res.drawable.ic_spellbook), contentDescription = null) },
                ),
            )
        }
        if (features.reference) {
            add(
                AppDestination(
                    key = REFERENCE,
                    label = stringResource(Res.string.destination_reference),
                    icon = { Icon(painterResource(Res.drawable.ic_reference), contentDescription = null) },
                ),
            )
        }
        if (features.favorites) {
            add(
                AppDestination(
                    key = FAVORITES,
                    label = stringResource(Res.string.destination_favorites),
                    icon = { Icon(painterResource(Res.drawable.ic_star), contentDescription = null) },
                ),
            )
        }
        if (features.settings) {
            add(
                AppDestination(
                    key = SETTINGS,
                    label = stringResource(Res.string.destination_settings),
                    icon = { Icon(painterResource(Res.drawable.ic_settings), contentDescription = null) },
                ),
            )
        }
    }
    var savedKey by rememberSaveable { mutableStateOf(destinations.firstOrNull()?.key.orEmpty()) }
    // A destination the brand turned off cannot stay selected.
    val selectedKey = destinations.firstOrNull { it.key == savedKey }?.key ?: destinations.firstOrNull()?.key
    // Keeps each destination's saved state (selection, scroll) while another one is shown.
    val stateHolder = rememberSaveableStateHolder()

    if (selectedKey == null) return
    AppScaffold(
        destinations = destinations,
        selectedKey = selectedKey,
        onDestinationSelected = { savedKey = it },
        modifier = modifier,
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) {
                    stateHolder.SaveableStateProvider(selectedKey) {
                        destinationContent(selectedKey)
                    }
                }
                // At the bottom so it never sits under the status bar or the screens' own top bars.
                OfflineBanner(visible = isOffline)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DndShellPreview() {
    PreviewTheme {
        DndShell(features = BrandFeatures(), isOffline = true) {
            EmptyState(
                title = stringResource(Res.string.bestiary_select_title),
                message = stringResource(Res.string.bestiary_select_message),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun DndShellTwoFeaturesPreview() {
    PreviewTheme {
        DndShell(features = BrandFeatures(favorites = false, settings = false), isOffline = false) {
            EmptyState(
                title = stringResource(Res.string.bestiary_select_title),
                message = stringResource(Res.string.bestiary_select_message),
            )
        }
    }
}
