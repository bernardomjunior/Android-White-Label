package com.bernardo.whitelabel.sample.dnd

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.bernardo.whitelabel.core.brand.BrandConfig
import com.bernardo.whitelabel.core.ui.adaptive.AppDestination
import com.bernardo.whitelabel.core.ui.adaptive.AppScaffold
import com.bernardo.whitelabel.core.ui.components.EmptyState
import com.bernardo.whitelabel.core.ui.theme.BrandTheme
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme
import com.bernardo.whitelabel.sample.dnd.generated.resources.Res
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_placeholder_message
import com.bernardo.whitelabel.sample.dnd.generated.resources.bestiary_placeholder_title
import com.bernardo.whitelabel.sample.dnd.generated.resources.destination_bestiary
import com.bernardo.whitelabel.sample.dnd.generated.resources.ic_bestiary
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private const val BESTIARY = "bestiary"

/**
 * Entry composable of the D&D sample app, the only one `:shared` calls. It reads the brand from
 * Koin, applies the theme and shows the adaptive shell. Koin must be started first.
 */
@Composable
fun DndApp(modifier: Modifier = Modifier) {
    val brand: BrandConfig = koinInject()
    BrandTheme(brand) {
        DndShell(modifier = modifier)
    }
}

/** Stateless-ish shell (only the selected destination is local state). Previewed below. */
@Composable
internal fun DndShell(modifier: Modifier = Modifier) {
    var selectedKey by rememberSaveable { mutableStateOf(BESTIARY) }
    val destinations = listOf(
        AppDestination(
            key = BESTIARY,
            label = stringResource(Res.string.destination_bestiary),
            icon = { Icon(painterResource(Res.drawable.ic_bestiary), contentDescription = null) },
        ),
    )

    AppScaffold(
        destinations = destinations,
        selectedKey = selectedKey,
        onDestinationSelected = { selectedKey = it },
        modifier = modifier,
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            EmptyState(
                title = stringResource(Res.string.bestiary_placeholder_title),
                message = stringResource(Res.string.bestiary_placeholder_message),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun DndShellPreview() {
    PreviewTheme { DndShell() }
}
