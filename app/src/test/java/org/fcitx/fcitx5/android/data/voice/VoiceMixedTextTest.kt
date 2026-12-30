/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceMixedTextTest {

    @Test
    fun insertsSpaceBetweenChineseAndEnglish() {
        assertEquals(
            "昨天是 Monday，today is 礼拜二",
            VoiceMixedText.normalize("昨天是Monday，today is礼拜二"),
        )
        assertEquals("用 iPhone 打开", VoiceMixedText.normalize("用iPhone打开"))
    }

    @Test
    fun keepsExistingMixedSpacingAndChineseDigits() {
        assertEquals(
            "昨天是 Monday， today is 礼拜二",
            VoiceMixedText.normalize("昨天是 Monday， today is 礼拜二"),
        )
        assertEquals("第2个", VoiceMixedText.normalize("第2个"))
    }

    @Test
    fun endpointJoinKeepsTheMixedBoundarySpace() {
        assertEquals("昨天是 Monday", VoiceStreamText.join("昨天是", "Monday"))
        assertEquals("today is 礼拜二", VoiceStreamText.join("today is", "礼拜二"))
        assertEquals("hello world", VoiceStreamText.join("hello", "world"))
        assertEquals("今天天气", VoiceStreamText.join("今天", "天气"))
    }

    @Test
    fun correctionCannotDropTheOtherLanguage() {
        assertEquals(
            "我明天开会 OK",
            VoiceMixedText.prefer("我明天开会 OK", "我明天开会好的"),
        )
        assertEquals(
            "明天 meeting 改到三点",
            VoiceMixedText.prefer("明天开会", "明天 meeting 改到三点"),
        )
        assertTrue(VoiceMixedText.isMixed("明天 meeting"))
        assertFalse(VoiceMixedText.isMixed("明天开会"))
    }
}
