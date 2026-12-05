package com.bernardo.whitelabel.core.ui.adaptive

import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark

/** One top-level place in the app. [label] is already localized by the caller. */
data class AppDestination(
    val key: String,
    val label: String,
    val icon: @Composable () -> Unit,
)

/**
 * The adaptive app shell. The navigation component follows the window size: a bottom bar on
 * compact windows (phones) and a navigation rail on wider ones (tablets, desktop windows).
 * It only knows destinations, never features.
 */
@Composable
fun AppScaffold(
    destinations: List<AppDestination>,
    selectedKey: String,
    onDestinationSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            destinations.forEach { destination ->
                item(
                    selected = destination.key == selectedKey,
                    onClick = { onDestinationSelected(destination.key) },
                    icon = destination.icon,
                    label = { Text(destination.label) },
                )
            }
        },
        content = content,
    )
}

@PreviewLightDark
@Composable
private fun AppScaffoldPreview() {
    MaterialExpressiveTheme {
        val destinations = listOf(
            AppDestination("one", "First", { Text("1") }),
            AppDestination("two", "Second", { Text("2") }),
        )
        AppScaffold(
            destinations = destinations,
            selectedKey = "one",
            onDestinationSelected = {},
        ) {
            Surface { Text("Content") }
        }
    }
}
