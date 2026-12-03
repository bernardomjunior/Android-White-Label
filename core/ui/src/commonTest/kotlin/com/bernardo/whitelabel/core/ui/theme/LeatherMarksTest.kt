package com.bernardo.whitelabel.core.ui.theme

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LeatherMarksTest {

    @Test
    fun theSameSizeAlwaysGivesTheSameHide() {
        assertEquals(leatherMarks(360f, 100f), leatherMarks(360f, 100f))
    }

    @Test
    fun largePiecesGetACoarserGrainInsteadOfEverMorePebbles() {
        assertTrue(leatherMarks(4000f, 3000f).pebbles.size < 3300)
    }

    @Test
    fun anEmptyPieceHasNoMarks() {
        val marks = leatherMarks(0f, 100f)

        assertTrue(marks.patches.isEmpty() && marks.pebbles.isEmpty())
    }
}
