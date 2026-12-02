package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DropdownMenu
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** The tallest a drop-down menu gets; longer menus scroll. */
private val MenuMaxHeight = 500.dp

/**
 * The app's drop-down menu: as tall as its items, up to [MenuMaxHeight]. Use it instead of the
 * Material menu so every menu has the same limit.
 */
@Composable
fun AppDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.heightIn(max = MenuMaxHeight),
        content = content,
    )
}
