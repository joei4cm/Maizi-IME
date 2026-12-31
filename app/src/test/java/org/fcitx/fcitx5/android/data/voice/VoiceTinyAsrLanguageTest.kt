/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class VoiceTinyAsrLanguageTest {

    @Test
    fun simplifiedLocalesUseHans() {
        assertEquals("zh-Hans", VoiceTinyAsrRecognizer.language(Locale.SIMPLIFIED_CHINESE))
        assertEquals("zh-Hans", VoiceTinyAsrRecognizer.language(Locale.CHINA))
        assertEquals("zh-Hans", VoiceTinyAsrRecognizer.language(Locale.US))
    }

    @Test
    fun traditionalLocalesUseHant() {
        assertEquals("zh-Hant", VoiceTinyAsrRecognizer.language(Locale.TRADITIONAL_CHINESE))
        assertEquals("zh-Hant", VoiceTinyAsrRecognizer.language(Locale.TAIWAN))
        assertEquals("zh-Hant", VoiceTinyAsrRecognizer.language(Locale.forLanguageTag("zh-HK")))
        assertEquals("zh-Hant", VoiceTinyAsrRecognizer.language(Locale.forLanguageTag("zh-Hant-TW")))
    }
}
