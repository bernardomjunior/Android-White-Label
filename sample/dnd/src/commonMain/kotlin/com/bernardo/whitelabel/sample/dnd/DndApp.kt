package com.bernardo.whitelabel.sample.dnd

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.ui.adaptive.AppDestination
import com.bernardo.whitelabel.core.ui.adaptive.AppScaffold
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.theme.BrandTheme
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.bestiary.presentation.BestiaryRoute
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_select_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_select_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_bestiary
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_spellbook
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_bestiary
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_spellbook
import com.bernardo.whitelabel.sample.dnd.spellbook.presentation.SpellbookRoute
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private const val BESTIARY = "bestiary"
private const val SPELLBOOK = "spellbook"

/**
 * Entry composable of the D&D sample app, the only one `:shared` calls. It reads the brand from
 * Koin, applies the theme and shows the adaptive shell. Koin must be started first.
 */
@Composable
fun DndApp(modifier: Modifier = Modifier) {
    val brand: BrandConfig = koinInject()
    BrandTheme(brand) {
        DndShell(modifier = modifier) { destination ->
            when (destination) {
                BESTIARY -> BestiaryRoute()
                SPELLBOOK -> SpellbookRoute()
            }
        }
    }
}

/**
 * The adaptive shell with the app's top-level destinations. Only the selected destination is
 * local state; [destinationContent] draws the selected one, so previews can pass placeholders.
 */
@Composable
internal fun DndShell(
    modifier: Modifier = Modifier,
    destinationContent: @Composable (key: String) -> Unit,
) {
    var selectedKey by rememberSaveable { mutableStateOf(BESTIARY) }
    val destinations = listOf(
        AppDestination(
            key = BESTIARY,
            label = stringResource(Res.string.destination_bestiary),
            icon = { Icon(painterResource(Res.drawable.ic_bestiary), contentDescription = null) },
        ),
        AppDestination(
            key = SPELLBOOK,
            label = stringResource(Res.string.destination_spellbook),
            icon = { Icon(painterResource(Res.drawable.ic_spellbook), contentDescription = null) },
        ),
    )
    // Keeps each destination's saved state (selection, scroll) while another one is shown.
    val stateHolder = rememberSaveableStateHolder()

    AppScaffold(
        destinations = destinations,
        selectedKey = selectedKey,
        onDestinationSelected = { selectedKey = it },
        modifier = modifier,
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            stateHolder.SaveableStateProvider(selectedKey) {
                destinationContent(selectedKey)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun DndShellPreview() {
    PreviewTheme {
        DndShell {
            EmptyState(
                title = stringResource(Res.string.bestiary_select_title),
                message = stringResource(Res.string.bestiary_select_message),
            )
        }
    }
}
