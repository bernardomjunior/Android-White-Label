package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * The app's vertical list: a `LazyColumn` that can also be dragged with the mouse (see
 * [mouseDragScroll]) and has a scrollbar on Desktop. Use it instead of `LazyColumn` so every list
 * scrolls the same way.
 */
@Composable
fun AppLazyColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: LazyListScope.() -> Unit,
) {
    Box(modifier = modifier, propagateMinConstraints = true) {
        LazyColumn(
            modifier = Modifier.mouseDragScroll(state, Orientation.Vertical),
            state = state,
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            horizontalAlignment = horizontalAlignment,
            content = content,
        )
        Box(modifier = Modifier.matchParentSize()) {
            VerticalListScrollbar(state, Modifier.align(Alignment.CenterEnd).fillMaxHeight())
        }
    }
}
