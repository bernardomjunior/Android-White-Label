package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/*
 * Scrollbars are a Desktop habit: there they are visible and can be dragged or clicked. On Android
 * nothing is drawn. A bar only shows when the content does not fit.
 */

/** The room a vertical scrollbar takes at the end of its container; zero where there is none. */
internal expect val scrollbarThickness: Dp

@Composable
internal expect fun VerticalListScrollbar(state: LazyListState, modifier: Modifier)

@Composable
internal expect fun VerticalColumnScrollbar(state: ScrollState, modifier: Modifier)

@Composable
internal expect fun HorizontalListScrollbar(state: LazyListState, modifier: Modifier)
