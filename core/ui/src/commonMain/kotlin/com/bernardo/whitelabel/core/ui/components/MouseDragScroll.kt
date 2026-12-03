package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import kotlin.math.abs
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Lets a scrolling container be dragged with the mouse: hold the left button and move. Compose
 * scrolls by touch and by wheel, but not by mouse drag. This also matters for touch screens on
 * Desktop, where the system commonly delivers a finger as a mouse. Real touch events are left to the
 * container itself.
 *
 * It behaves like a touch scroll: a press that barely moves is still a click on the item under it,
 * a release while moving keeps scrolling and slows down, a press stops that movement without
 * clicking, and parents that react to scrolling (a collapsing top bar) are told about it.
 *
 * Put it on the container itself, before any scroll modifier. Features should use [AppLazyColumn],
 * [AppLazyRow] and [AppScrollColumn], which already include it.
 */
@Composable
fun Modifier.mouseDragScroll(state: ScrollableState, orientation: Orientation): Modifier {
    // Turns a pointer movement into a scroll amount (and back). Dragging towards the start scrolls
    // forward; in right-to-left layouts a row starts at the right, so there it is the other way.
    val mirrored = orientation == Orientation.Horizontal && LocalLayoutDirection.current == LayoutDirection.Rtl
    val sign = if (mirrored) 1f else -1f
    val flingBehavior = ScrollableDefaults.flingBehavior()
    val scope = rememberCoroutineScope()
    val dispatcher = remember { NestedScrollDispatcher() }
    val connection = remember { object : NestedScrollConnection {} }
    return nestedScroll(connection, dispatcher).pointerInput(state, orientation, sign, flingBehavior) {
        fun Offset.along() = if (orientation == Orientation.Vertical) y else x
        fun offset(value: Float) =
            if (orientation == Orientation.Vertical) Offset(0f, value) else Offset(value, 0f)
        fun velocity(value: Float) =
            if (orientation == Orientation.Vertical) Velocity(0f, value) else Velocity(value, 0f)

        // Offers a pointer movement to the parents, the container and the parents again.
        // Returns how much of it was used.
        fun scrollNested(delta: Float, source: NestedScrollSource, scrollBy: (Float) -> Float): Float {
            val before = dispatcher.dispatchPreScroll(offset(delta), source).along()
            val remaining = delta - before
            val used = scrollBy(remaining * sign) * sign
            val after = dispatcher.dispatchPostScroll(offset(used), offset(remaining - used), source).along()
            return before + used + after
        }

        suspend fun fling(speed: Float) {
            val before = dispatcher.dispatchPreFling(velocity(speed))
            val available = speed - if (orientation == Orientation.Vertical) before.y else before.x
            var left = available
            state.scroll {
                val container = this
                val nested = object : ScrollScope {
                    override fun scrollBy(pixels: Float): Float =
                        scrollNested(pixels * sign, NestedScrollSource.SideEffect) { container.scrollBy(it) } * sign
                }
                left = with(flingBehavior) { nested.performFling(available * sign) } * sign
            }
            dispatcher.dispatchPostFling(velocity(available - left), velocity(left))
        }

        var flingJob: Job? = null
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (flingJob?.isActive == true) {
                flingJob?.cancel()
                // Consumed before the items see it, so stopping a moving list does not click.
                down.consume()
            }
            if (down.type != PointerType.Mouse || !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
            val tracker = VelocityTracker()
            tracker.addPosition(down.uptimeMillis, down.position)
            var dragging = false
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                tracker.addPosition(change.uptimeMillis, change.position)
                if (!change.pressed) {
                    if (dragging) {
                        change.consume()
                        val speed = tracker.calculateVelocity()
                        val along = if (orientation == Orientation.Vertical) speed.y else speed.x
                        flingJob = scope.launch { fling(along) }
                    }
                    break
                }
                val moved = if (dragging) {
                    change.positionChange().along()
                } else {
                    // Something inside (another scrollable, a text selection) took the movement.
                    if (change.isConsumed && change.previousPressed) break
                    val total = (change.position - down.position).along()
                    if (abs(total) <= viewConfiguration.touchSlop) continue
                    dragging = true
                    total
                }
                scrollNested(moved, NestedScrollSource.UserInput, state::dispatchRawDelta)
                change.consume()
            }
        }
    }
}
