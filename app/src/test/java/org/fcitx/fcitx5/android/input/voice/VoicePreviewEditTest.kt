/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoicePreviewEditTest {

    @Test
    fun unchangedTextHasNoSpan() {
        assertNull(VoicePreviewEdit.span("今天天气很好", "今天天气很好"))
    }

    @Test
    fun correctionReplacesOnlyTheChangedWord() {
        val span = VoicePreviewEdit.span("我明天去医院", "我明天去公司")!!
        assertEquals(4, span.start)
        assertEquals(6, span.end)
        assertEquals("公司", span.replacement)
    }

    @Test
    fun appendKeepsTheExistingPrefix() {
        val span = VoicePreviewEdit.span("今天", "今天天气")!!
        assertEquals(2, span.start)
        assertEquals(2, span.end)
        assertEquals("天气", span.replacement)
    }

    @Test
    fun shorterCorrectionDeletesTheTail() {
        val span = VoicePreviewEdit.span("我们下午三点", "我们下午")!!
        assertEquals(4, span.start)
        assertEquals(6, span.end)
        assertEquals("", span.replacement)
    }
}
