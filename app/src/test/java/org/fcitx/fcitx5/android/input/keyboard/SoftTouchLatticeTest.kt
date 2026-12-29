/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SoftTouchLatticeTest {

    @Before
    fun reset() {
        SoftTouchLattice.hold = false
        SoftTouchLattice.clear()
        SoftTouchOffset.resetForTest()
    }

    @Test
    fun reachableTailIsLeftAlone() {
        assertTrue(SoftPinyinPrefix.isReachableTail("zho"))
        assertTrue(SoftPinyinPrefix.isReachableTail("nihao"))
        assertFalse(SoftPinyinPrefix.isReachableTail("zhp"))
        note("zho")
        assertNull(SoftTouchLattice.correction("zho"))
    }

    @Test
    fun unreachableTailTakesTheCheaperAlternate() {
        SoftTouchLattice.note(SoftTouchLattice.Stroke('z'))
        SoftTouchLattice.note(SoftTouchLattice.Stroke('h'))
        SoftTouchLattice.note(SoftTouchLattice.Stroke('p', 'o', 4f))
        assertEquals("zho", SoftTouchLattice.correction("zhp"))
    }

    @Test
    fun cheaperOfTwoFixesWins() {
        SoftTouchLattice.note(SoftTouchLattice.Stroke('z', 'x', 9f))
        SoftTouchLattice.note(SoftTouchLattice.Stroke('h'))
        SoftTouchLattice.note(SoftTouchLattice.Stroke('p', 'o', 2f))
        assertEquals("zho", SoftTouchLattice.correction("zhp"))
    }

    @Test
    fun twoMissesCanBothBeReplaced() {
        SoftTouchLattice.note(SoftTouchLattice.Stroke('x', 'z', 3f))
        SoftTouchLattice.note(SoftTouchLattice.Stroke('p', 'h', 3f))
        // "xp" is not pinyin; swapping both letters yields "zh".
        assertFalse(SoftPinyinPrefix.isReachableTail("xp"))
        assertEquals("zh", SoftTouchLattice.correction("xp"))
    }

    @Test
    fun confidentOffsetMovesTowardTheTapAndStaysClamped() {
        repeat(12) {
            SoftTouchOffset.observe('g', 30f, 20f, keyWidth = 80f, keyHeight = 100f)
        }
        assertEquals(80f * SoftTouchOffset.CLAMP_FRACTION, SoftTouchOffset.dx('g'), 0.01f)
        assertEquals(100f * SoftTouchOffset.CLAMP_FRACTION, SoftTouchOffset.dy('g'), 0.01f)
        assertEquals(0f, SoftTouchOffset.dx('h'), 0f)
    }

    private fun note(text: String) {
        text.forEach { SoftTouchLattice.note(SoftTouchLattice.Stroke(it)) }
    }
}
