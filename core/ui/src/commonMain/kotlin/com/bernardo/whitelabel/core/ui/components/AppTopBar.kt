package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme

/**
 * A screen with the expressive large top app bar (with optional [actions]) above [content]. When scrollable content (a lazy
 * list, a vertical scroll) scrolls down, the bar collapses to its small size, and it expands again
 * when scrolled back to the top. Texts are localized by the caller. Wraps the experimental Material
 * APIs so features do not need the opt-ins.
 */
@Composable
fun AppTopBarLayout(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Column(modifier = modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection)) {
        LargeFlexibleTopAppBar(
            title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            subtitle = subtitle?.let { { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
            navigationIcon = navigationIcon,
            actions = actions,
            scrollBehavior = scrollBehavior,
            // Transparent so the page background runs behind the bar. Content never scrolls under it.
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                scrolledContainerColor = Color.Transparent,
            ),
        )
        content()
    }
}

@PreviewLightDark
@Composable
private fun AppTopBarLayoutPreview() {
    PreviewTheme {
        Surface {
            AppTopBarLayout(title = "Bestiary", subtitle = "4 monsters") {
                LazyColumn { items(20) { Text("Row $it") } }
            }
        }
    }
}
