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
        assertEquals("zh-Hans", VoiceTinyAsrLang.fromLocale(Locale.SIMPLIFIED_CHINESE).code)
        assertEquals("zh-Hans", VoiceTinyAsrLang.fromLocale(Locale.CHINA).code)
    }

    @Test
    fun traditionalLocalesUseHant() {
        assertEquals("zh-Hant", VoiceTinyAsrLang.fromLocale(Locale.TRADITIONAL_CHINESE).code)
        assertEquals("zh-Hant", VoiceTinyAsrLang.fromLocale(Locale.TAIWAN).code)
        assertEquals("zh-Hant", VoiceTinyAsrLang.fromLocale(Locale.forLanguageTag("zh-HK")).code)
        assertEquals("zh-Hant", VoiceTinyAsrLang.fromLocale(Locale.forLanguageTag("zh-Hant-TW")).code)
    }
}
