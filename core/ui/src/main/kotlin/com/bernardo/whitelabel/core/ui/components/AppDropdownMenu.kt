package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The tallest a drop-down menu gets; longer menus scroll. */
private val MenuMaxHeight = 500.dp

/**
 * The app's drop-down menu: as tall as its items, up to [MenuMaxHeight], and scrollable by mouse drag
 * too. Use it instead of the Material menu so every menu behaves the same.
 */
@Composable
fun AppDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.heightIn(max = MenuMaxHeight).mouseDragScroll(scrollState, Orientation.Vertical),
        scrollState = scrollState,
        content = content,
    )
}
