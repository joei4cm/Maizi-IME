/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class JapaneseFlickTest {

    @Before
    fun reset() {
        JapaneseFlick.clear()
    }

    @Test
    fun flickDirectionsPickKana() {
        val ka = JapaneseFlick.rows[0][1]
        assertEquals("か", ka.kana(JapaneseFlick.Direction.Tap))
        assertEquals("き", ka.kana(JapaneseFlick.Direction.Left))
        assertEquals("く", ka.kana(JapaneseFlick.Direction.Up))
        assertEquals("け", ka.kana(JapaneseFlick.Direction.Right))
        assertEquals("こ", ka.kana(JapaneseFlick.Direction.Down))
    }

    @Test
    fun shortMoveStaysTap() {
        assertEquals(
            JapaneseFlick.Direction.Tap,
            JapaneseFlick.direction(4f, -3f, 20f),
        )
        assertEquals(
            JapaneseFlick.Direction.Left,
            JapaneseFlick.direction(-40f, 4f, 20f),
        )
        assertEquals(
            JapaneseFlick.Direction.Up,
            JapaneseFlick.direction(2f, -40f, 20f),
        )
    }

    @Test
    fun kanaBecomesRomaji() {
        assertEquals(JapaneseFlick.Stroke(0, "ka"), JapaneseFlick.typeKana("か"))
        assertEquals(JapaneseFlick.Stroke(0, "nn"), JapaneseFlick.typeKana("ん"))
        assertEquals(JapaneseFlick.Stroke(0, "xtu"), JapaneseFlick.typeKana("っ"))
    }

    @Test
    fun dakutenRewritesLastKana() {
        JapaneseFlick.typeKana("か")
        assertEquals(JapaneseFlick.Stroke(1, "ga"), JapaneseFlick.modify(JapaneseFlick.Modifier.Dakuten))
        assertEquals(listOf("が"), JapaneseFlick.moraeForTest())
    }

    @Test
    fun dakutenKeepsSmallKana() {
        JapaneseFlick.typeKana("き")
        JapaneseFlick.typeKana("ゃ")
        assertEquals(
            JapaneseFlick.Stroke(2, "gixya"),
            JapaneseFlick.modify(JapaneseFlick.Modifier.Dakuten),
        )
        assertEquals(listOf("ぎ", "ゃ"), JapaneseFlick.moraeForTest())
    }

    @Test
    fun cycleOnHaGoesThroughPa() {
        JapaneseFlick.typeKana("は")
        assertEquals("ba", JapaneseFlick.modify(JapaneseFlick.Modifier.Cycle)?.romaji)
        assertEquals("pa", JapaneseFlick.modify(JapaneseFlick.Modifier.Cycle)?.romaji)
        assertEquals("ha", JapaneseFlick.modify(JapaneseFlick.Modifier.Cycle)?.romaji)
    }

    @Test
    fun modifierWithoutKanaDoesNothing() {
        assertNull(JapaneseFlick.modify(JapaneseFlick.Modifier.Cycle))
    }
}
