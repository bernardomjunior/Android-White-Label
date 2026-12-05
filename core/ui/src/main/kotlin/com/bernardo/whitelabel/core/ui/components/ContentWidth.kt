package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Widest a block of reading content should get, so text is not stretched across a large desktop window. */
val MaxContentWidth = 840.dp

/** Caps the width at [MaxContentWidth]. Combine with centering in the parent. */
fun Modifier.contentMaxWidth(): Modifier = widthIn(max = MaxContentWidth)
