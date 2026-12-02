package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.abs

/**
 * Lets a horizontally scrolling row be dragged with the mouse: hold the left button and move. Compose
 * scrolls lists by touch and by wheel, but not by mouse drag. Touch is left to the list itself.
 *
 * A press that barely moves is still a click on the item under it; once it moves further than the
 * touch slop it becomes a drag, and the item is not clicked.
 */
@Composable
fun Modifier.horizontalMouseDragScroll(state: ScrollableState): Modifier {
    // In right-to-left layouts the row starts at the right, so the same movement scrolls the other way.
    val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) -1f else 1f
    return pointerInput(state, direction) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (down.type != PointerType.Mouse || !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
            var dragging = false
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) {
                    // Releasing after a drag must not click the item under the pointer.
                    if (dragging) change.consume()
                    break
                }
                val moved = if (dragging) {
                    change.positionChange().x
                } else {
                    // Something inside (another scrollable) took the movement.
                    if (change.isConsumed) break
                    val total = change.position.x - down.position.x
                    if (abs(total) <= viewConfiguration.touchSlop) continue
                    dragging = true
                    total
                }
                state.dispatchRawDelta(moved * direction)
                change.consume()
            }
        }
    }
}
