/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class VoiceTinyAsrLangTest {

    @Test
    fun autoFollowsTheSystemLanguage() {
        assertEquals(VoiceTinyAsrLang.ZhHans, VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Auto, Locale.CHINA))
        assertEquals(VoiceTinyAsrLang.ZhHant, VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Auto, Locale.TAIWAN))
        assertEquals(VoiceTinyAsrLang.En, VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Auto, Locale.US))
        assertEquals(VoiceTinyAsrLang.Ja, VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Auto, Locale.JAPAN))
        assertEquals(VoiceTinyAsrLang.Fr, VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Auto, Locale.FRANCE))
        assertEquals(VoiceTinyAsrLang.De, VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Auto, Locale.GERMANY))
    }

    @Test
    fun explicitChoiceWinsOverTheSystemLanguage() {
        assertEquals(
            VoiceTinyAsrLang.Ja,
            VoiceTinyAsrLang.resolve(VoiceTinyAsrLang.Ja, Locale.CHINA),
        )
    }

    @Test
    fun englishUsesTheMoreAccuratePack() {
        assertEquals("en-ru-uk", VoiceTinyAsrLang.En.pack)
        assertEquals("en-es-it-pt", VoiceTinyAsrLang.Es.pack)
        assertEquals("zh", VoiceTinyAsrLang.ZhHant.pack)
    }

    @Test
    fun unknownSystemLanguageFallsBackToChinese() {
        assertEquals(
            VoiceTinyAsrLang.ZhHans,
            VoiceTinyAsrLang.fromLocale(Locale.forLanguageTag("eo")),
        )
    }
}
