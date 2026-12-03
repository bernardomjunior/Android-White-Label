package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * The app's scrolling column: scrolls vertically, can also be dragged with the mouse (see
 * [mouseDragScroll]) and has a scrollbar on Desktop. Use it instead of `verticalScroll`.
 *
 * The content keeps clear of the scrollbar.
 */
@Composable
fun AppScrollColumn(
    modifier: Modifier = Modifier,
    state: ScrollState = rememberScrollState(),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier, propagateMinConstraints = true) {
        Column(
            modifier = Modifier
                .mouseDragScroll(state, Orientation.Vertical)
                .verticalScroll(state)
                .padding(end = scrollbarThickness),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
        Box(modifier = Modifier.matchParentSize()) {
            VerticalColumnScrollbar(state, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
        }
    }
}
