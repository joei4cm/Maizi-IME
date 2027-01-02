/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.fcitx.fcitx5.android.input.keyboard.SpaceCandidatePick.Action
import org.junit.Assert.assertEquals
import org.junit.Test

class SpaceCandidatePickTest {

    @Test
    fun composingSpacePicksFirstCandidate() {
        assertEquals(Action.SelectCandidate, SpaceCandidatePick.decide(spaceIsPickKey = true, composing = true))
    }

    @Test
    fun predictionSpaceDismissesAssociation() {
        assertEquals(Action.DismissPrediction, SpaceCandidatePick.decide(spaceIsPickKey = true, composing = false))
        assertEquals(Action.DismissPrediction, SpaceCandidatePick.decide(spaceIsPickKey = false, composing = false))
    }

    @Test
    fun englishWordHintKeepsTypedLetters() {
        assertEquals(Action.PassThrough, SpaceCandidatePick.decide(spaceIsPickKey = false, composing = true))
    }

    @Test
    fun japaneseSpaceGoesToAnthy() {
        assertEquals(
            false,
            SpaceCandidatePick.picksFirstCandidate("anthy", englishCommitsLetters = false),
        )
        assertEquals(
            true,
            SpaceCandidatePick.picksFirstCandidate("pinyin", englishCommitsLetters = false),
        )
        assertEquals(
            false,
            SpaceCandidatePick.picksFirstCandidate("keyboard-us", englishCommitsLetters = true),
        )
    }
}
