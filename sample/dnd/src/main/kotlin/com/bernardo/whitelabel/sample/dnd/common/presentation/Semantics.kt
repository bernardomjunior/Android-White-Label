package com.bernardo.whitelabel.sample.dnd.common.presentation

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics

/** Marks a section title, so screen readers can jump from heading to heading. */
internal fun Modifier.heading(): Modifier = semantics { heading() }

/**
 * For a visual that only repeats what the text beside it says (a letter in a circle): screen
 * readers skip it. With [description] the visual is read as that text instead.
 */
internal fun Modifier.decorative(description: String? = null): Modifier = clearAndSetSemantics {
    if (description != null) contentDescription = description
}
