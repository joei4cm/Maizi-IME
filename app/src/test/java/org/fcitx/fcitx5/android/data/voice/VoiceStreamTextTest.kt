/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceStreamTextTest {

    @Test
    fun chineseJoinsWithoutSpace() {
        assertEquals("今天天气", VoiceStreamText.join("今天", "天气"))
    }

    @Test
    fun englishWordsKeepASpace() {
        assertEquals("hello world", VoiceStreamText.join("hello", "world"))
    }

    @Test
    fun laterAudioCanRewriteTheTail() {
        val first = VoiceStreamText.join("", "我在哪里")
        val revised = VoiceStreamText.join("", "我在那里")
        assertEquals("我在哪里", first)
        assertEquals("我在那里", revised)
    }

    @Test
    fun endpointCommitsTheTail() {
        val stable = VoiceStreamText.commitPartial("", "你好")
        assertEquals("你好世界", VoiceStreamText.join(stable, "世界"))
    }

    @Test
    fun endpointDoesNotDoubleThePeriod() {
        assertEquals("今天天气很好。我们出去", VoiceStreamText.join("今天天气很好。", "。我们出去"))
        assertEquals("今天天气很好。", VoiceStreamText.join("今天天气很好。", "。"))
        assertEquals("今天天气很好。我们出去", VoiceStreamText.join("今天天气很好", "。我们出去"))
    }
}
