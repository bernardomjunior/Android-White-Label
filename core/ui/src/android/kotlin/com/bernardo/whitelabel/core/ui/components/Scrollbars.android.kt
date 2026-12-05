package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Touch screens on Android scroll without visible bars.

internal actual val scrollbarThickness: Dp = 0.dp

@Composable
internal actual fun VerticalListScrollbar(state: LazyListState, modifier: Modifier) = Unit

@Composable
internal actual fun VerticalColumnScrollbar(state: ScrollState, modifier: Modifier) = Unit

@Composable
internal actual fun HorizontalListScrollbar(state: LazyListState, modifier: Modifier) = Unit
