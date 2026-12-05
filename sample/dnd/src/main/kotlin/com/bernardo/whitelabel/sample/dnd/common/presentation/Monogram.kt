package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Short text (a letter, a level) in a tinted circle, used as a list avatar. It grows with the
 * text, so a large font size does not clip it.
 *
 * Screen readers skip it by default, because the row's own text says the same thing. Pass
 * [description] when the circle holds information of its own (the initiative number).
 */
@Composable
internal fun Monogram(text: String, modifier: Modifier = Modifier, description: String? = null) {
    Surface(
        modifier = modifier.defaultMinSize(minWidth = 40.dp, minHeight = 40.dp).decorative(description),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(text, style = MaterialTheme.typography.titleMedium)
        }
    }
}
