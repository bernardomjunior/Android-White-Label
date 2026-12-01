package com.bernardo.whitelabel.core.ui.components

import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.bernardo.whitelabel.core.ui.theme.PreviewTheme

/**
 * Expressive large top app bar with an optional subtitle and navigation icon. Texts are localized
 * by the caller. Wraps the experimental Material API so features do not need the opt-in.
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    navigationIcon: @Composable () -> Unit = {},
) {
    LargeFlexibleTopAppBar(
        title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        subtitle = subtitle?.let { { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
        navigationIcon = navigationIcon,
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun AppTopBarPreview() {
    PreviewTheme {
        Surface { AppTopBar(title = "Bestiary", subtitle = "4 monsters") }
    }
}
