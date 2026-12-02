package com.bernardo.whitelabel.core.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PaperMarksTest {

    @Test
    fun theSameSizeAlwaysGivesTheSamePage() {
        assertEquals(paperMarks(360f, 800f), paperMarks(360f, 800f))
    }

    @Test
    fun largeWindowsStopGrowingTheNumberOfMarks() {
        assertEquals(paperMarks(4000f, 3000f).fibers.size, paperMarks(8000f, 6000f).fibers.size)
        assertEquals(paperMarks(4000f, 3000f).specks.size, paperMarks(8000f, 6000f).specks.size)
    }

    @Test
    fun anEmptyPageHasNoMarks() {
        val marks = paperMarks(0f, 800f)

        assertTrue(marks.stains.isEmpty() && marks.fibers.isEmpty() && marks.specks.isEmpty())
    }
}
