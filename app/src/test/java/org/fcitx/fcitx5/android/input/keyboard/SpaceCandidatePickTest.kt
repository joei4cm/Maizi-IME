/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpaceCandidatePickTest {

    @Test
    fun composingSpacePicksFirstCandidate() {
        assertTrue(SpaceCandidatePick.selectsCandidate(spaceIsPickKey = true, composing = true))
    }

    @Test
    fun predictionSpaceDoesNotPickAssociation() {
        assertFalse(SpaceCandidatePick.selectsCandidate(spaceIsPickKey = true, composing = false))
    }

    @Test
    fun englishWordHintNeverPicksWithSpace() {
        assertFalse(SpaceCandidatePick.selectsCandidate(spaceIsPickKey = false, composing = true))
        assertFalse(SpaceCandidatePick.selectsCandidate(spaceIsPickKey = false, composing = false))
    }
}
