/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class JapaneseRomajiCorrectorTest {

    @Before
    fun reset() {
        JapaneseRomajiCorrector.clear()
    }

    @Test
    fun validRomajiIsKept() {
        assertEquals('k', JapaneseRomajiCorrector.correctLetter('k'))
        assertEquals('a', JapaneseRomajiCorrector.correctLetter('a'))
        assertTrue(JapaneseRomajiCorrector.isValidPrefix("sha"))
        assertTrue(JapaneseRomajiCorrector.isValidPrefix("tsu"))
    }

    @Test
    fun neighborRestoresOnlyChoice() {
        JapaneseRomajiCorrector.correctLetter('v')
        // vq 拼不成罗马字，旁边只有 a 能接成 va
        assertEquals('a', JapaneseRomajiCorrector.correctLetter('q'))
    }

    @Test
    fun ambiguousMissIsLeftAlone() {
        JapaneseRomajiCorrector.correctLetter('k')
        // kv 的邻键都接不成罗马字，保持原字母
        val kept = JapaneseRomajiCorrector.correctLetter('v')
        assertEquals('v', kept)
    }

    @Test
    fun prefixCanGrowIntoPredictionStem() {
        assertTrue(JapaneseRomajiCorrector.isValidPrefix("wat"))
        assertFalse(JapaneseRomajiCorrector.isValidPrefix("wq"))
    }
}
