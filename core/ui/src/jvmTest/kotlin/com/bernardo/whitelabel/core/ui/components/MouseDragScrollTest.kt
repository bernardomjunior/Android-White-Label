package com.bernardo.whitelabel.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class MouseDragScrollTest {

    private val listState = LazyListState()
    private var clicks = 0

    private fun ComposeUiTest.showRow() = setContent {
        LazyRow(state = listState, modifier = Modifier.width(300.dp).testTag("row").horizontalMouseDragScroll(listState)) {
            items(20) { Box(Modifier.width(100.dp).height(40.dp).clickable { clicks++ }) }
        }
    }

    private val ComposeUiTest.scrolled: Boolean
        get() {
            waitForIdle()
            return listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }

    private fun ComposeUiTest.drag(by: Float) = onNodeWithTag("row").performMouseInput {
        moveTo(center)
        press()
        repeat(10) { moveBy(Offset(by / 10, 0f)) }
        release()
    }

    @Test
    fun draggingWithTheLeftButtonScrollsWithoutClicking() = runComposeUiTest {
        showRow()

        drag(by = -150f)

        assertTrue(scrolled)
        assertEquals(0, clicks)
    }

    @Test
    fun draggingBackReturnsToTheStart() = runComposeUiTest {
        showRow()

        drag(by = -150f)
        drag(by = 250f)

        assertEquals(false, scrolled)
    }

    @Test
    fun aPressWithoutMovementStillClicks() = runComposeUiTest {
        showRow()

        onNodeWithTag("row").performMouseInput {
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

        onNodeWithTag("row").performMouseInput {
            moveTo(center)
            moveBy(Offset(-150f, 0f))
        }

        assertEquals(false, scrolled)
    }
}
