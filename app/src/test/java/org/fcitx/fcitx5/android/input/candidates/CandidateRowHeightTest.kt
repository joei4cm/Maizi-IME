/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.candidates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CandidateRowHeightTest {

    @Test
    fun defaultCommentRowIsShorterThanTheOldThickBar() {
        assertEquals(40, CandidateItemUi.rowHeightDp(showComment = false, textFontSize = 20))
        assertEquals(48, CandidateItemUi.rowHeightDp(showComment = true, textFontSize = 20))
        assertTrue(CandidateItemUi.rowHeightDp(showComment = true, textFontSize = 20) < 64)
    }

    @Test
    fun largerCandidateTextStillGetsRoomForTheComment() {
        val tall = CandidateItemUi.rowHeightDp(showComment = true, textFontSize = 32)
        assertTrue(tall >= 32 + 16 + 12)
    }
}
