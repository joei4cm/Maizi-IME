/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceContextCorrectTest {

    @Test
    fun stripsRepeatedPrefixFromPreviousText() {
        assertEquals("天气不错", VoiceContextCorrect.apply("今天", "今天天气不错"))
        assertEquals("hello", VoiceContextCorrect.apply("say ", "say hello"))
    }

    @Test
    fun singleCharOverlapIsKept() {
        assertEquals("好的", VoiceContextCorrect.apply("你", "好的"))
    }

    @Test
    fun stripsRecognizerJunk() {
        assertEquals("你好", VoiceContextCorrect.apply("", "你\uFFFD好"))
        assertEquals("你好", VoiceContextCorrect.apply("", "<unk>你好"))
        assertEquals("打开 App", VoiceContextCorrect.apply("", "打开App"))
    }

    @Test
    fun stripsLeadingFiller() {
        assertEquals("我们走吧", VoiceContextCorrect.apply("", "嗯，我们走吧"))
        assertEquals("开始", VoiceContextCorrect.apply("那就", "那个开始"))
    }

    @Test
    fun predictsNextWordFromTail() {
        assertEquals(listOf("们", "的", "是", "在", "想", "要"), VoiceNextWord.predict("我"))
        assertEquals("时候", VoiceNextWord.predict("你说什么").first())
        assertEquals("same", VoiceNextWord.predict("see the").first())
    }
}
