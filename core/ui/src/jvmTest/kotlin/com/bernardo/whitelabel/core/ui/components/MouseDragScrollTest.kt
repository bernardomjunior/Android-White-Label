package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MouseDragScrollTest {

    private val listState = LazyListState()
    private val columnState = ScrollState(0)
    private var clicks = 0

    /** What a parent such as a collapsing top bar is told while the list scrolls. */
    private val parent = object : NestedScrollConnection {
        var offered = 0f
        var flingEnded = false

        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            offered += available.y
            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            flingEnded = true
            return Velocity.Zero
        }
    }

    private fun ComposeUiTest.showRow() = setContent {
        LazyRow(
            state = listState,
            modifier = Modifier.width(300.dp).testTag("list").mouseDragScroll(listState, Orientation.Horizontal),
        ) {
            items(20) { Box(Modifier.width(100.dp).height(40.dp).clickable { clicks++ }) }
        }
    }

    private fun ComposeUiTest.showList() = setContent {
        Box(Modifier.nestedScroll(parent)) {
            AppLazyColumn(state = listState, modifier = Modifier.width(100.dp).height(300.dp).testTag("list")) {
                items(200) { Box(Modifier.width(100.dp).height(50.dp).clickable { clicks++ }) }
            }
        }
    }

    private fun ComposeUiTest.showColumn() = setContent {
        AppScrollColumn(Modifier.width(100.dp).height(300.dp).testTag("list"), state = columnState) {
            repeat(40) { Box(Modifier.width(100.dp).height(50.dp).clickable { clicks++ }) }
        }
    }

    private val ComposeUiTest.scrolled: Boolean
        get() {
            waitForIdle()
            return listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }

    /** Drags and holds still before releasing, so the release does not keep the content moving. */
    private fun ComposeUiTest.drag(by: Offset) = onNodeWithTag("list").performMouseInput {
        moveTo(center)
        press()
        repeat(10) { moveBy(by / 10f) }
        advanceEventTime(200)
        moveBy(Offset.Zero)
        release()
    }

    private fun ComposeUiTest.flick() = onNodeWithTag("list").performMouseInput {
        moveTo(center)
        press()
        repeat(5) { moveBy(Offset(0f, -20f)) }
        release()
    }

    @Test
    fun draggingARowWithTheLeftButtonScrollsWithoutClicking() = runComposeUiTest {
        showRow()

        drag(Offset(-150f, 0f))

        assertTrue(scrolled)
        assertEquals(0, clicks)
    }

    @Test
    fun draggingBackReturnsToTheStart() = runComposeUiTest {
        showRow()

        drag(Offset(-150f, 0f))
        drag(Offset(250f, 0f))

        assertEquals(false, scrolled)
    }

    @Test
    fun aPressWithoutMovementStillClicks() = runComposeUiTest {
        showRow()

        onNodeWithTag("list").performMouseInput {
            moveTo(center)
            press()
            release()
        }

        assertEquals(false, scrolled)
        assertEquals(1, clicks)
    }

    @Test
    fun movingWithoutHoldingTheButtonDoesNotScroll() = runComposeUiTest {
        showRow()

        onNodeWithTag("list").performMouseInput {
            moveTo(center)
            moveBy(Offset(-150f, 0f))
        }

        assertEquals(false, scrolled)
    }

    @Test
    fun draggingAListUpScrollsItAndTellsTheParent() = runComposeUiTest {
        showList()

        drag(Offset(0f, -150f))

        assertTrue(scrolled)
        assertEquals(0, clicks)
        assertTrue(parent.offered < 0f)
    }

    @Test
    fun releasingWhileMovingKeepsScrolling() = runComposeUiTest {
        showList()

        flick()
        waitForIdle()

        // The drag itself covers 100 px, which is two rows.
        assertTrue(listState.firstVisibleItemIndex > 2)
        assertTrue(parent.flingEnded)
    }

    @Test
    fun pressingAMovingListStopsItWithoutClicking() = runComposeUiTest {
        showList()
        waitForIdle()
        mainClock.autoAdvance = false

        flick()
        mainClock.advanceTimeBy(50)
        onNodeWithTag("list").performMouseInput {
            press()
            release()
        }
        mainClock.advanceTimeByFrame()
        val stoppedAt = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        mainClock.advanceTimeBy(500)

        assertEquals(stoppedAt, listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset)
        assertEquals(0, clicks)
    }

    @Test
    fun aScrollingColumnCanBeDraggedToo() = runComposeUiTest {
        showColumn()

        drag(Offset(0f, -150f))
        waitForIdle()

        assertTrue(columnState.value > 0)
        assertEquals(0, clicks)
    }

    @Test
    fun theScrollbarCanBeDragged() = runComposeUiTest {
        showList()

        onNodeWithTag("list").performMouseInput {
            // On the bar, near the top, where the thumb is while the list is at its start.
            moveTo(Offset(width - 4f, 10f))
            press()
            repeat(10) { moveBy(Offset(0f, 10f)) }
            release()
        }

        // Dragging the thumb down moves forward through the list; dragging the content would not.
        assertTrue(scrolled)
        assertEquals(0, clicks)
    }

    @Test
    fun touchStillScrollsTheList() = runComposeUiTest {
        showList()

        onNodeWithTag("list").performTouchInput { swipeUp() }

        assertTrue(scrolled)
        assertEquals(0, clicks)
    }
}
