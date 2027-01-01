/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class VoiceTinyAsrLidTest {

    @Test
    fun systemScriptIsTheFirstCandidate() {
        val zh = VoiceTinyAsrLid.candidates(Locale.TAIWAN).split(',')
        assertEquals("zh-Hant", zh.first())
        assertTrue(zh.contains("zh-Hans"))
        assertTrue(zh.indexOf("zh-Hant") < zh.indexOf("zh-Hans"))

        val uz = VoiceTinyAsrLid.candidates(Locale.forLanguageTag("uz-Cyrl")).split(',')
        assertEquals("uz-Cyrl", uz.first())
        assertTrue(uz.indexOf("uz-Cyrl") < uz.indexOf("uz-Latn"))
    }

    @Test
    fun shortSpeechNeedsAHigherConfidence() {
        assertFalse(VoiceTinyAsrLid.sureEnough(800, 0.99f))
        assertFalse(VoiceTinyAsrLid.sureEnough(1500, 0.80f))
        assertTrue(VoiceTinyAsrLid.sureEnough(1500, 0.90f))
        assertTrue(VoiceTinyAsrLid.sureEnough(6000, 0.65f))
        assertFalse(VoiceTinyAsrLid.sureEnough(6000, 0.55f))
    }

    @Test
    fun eachSpeechStepIsCheckedOnce() {
        assertNull(VoiceTinyAsrLid.dueStep(900, 0))
        assertEquals(1000, VoiceTinyAsrLid.dueStep(1200, 0))
        assertNull(VoiceTinyAsrLid.dueStep(1500, 1000))
        assertEquals(2000, VoiceTinyAsrLid.dueStep(2400, 1000))
    }

    @Test
    fun sameLanguageKeepsTheLiveSession() {
        assertFalse(VoiceTinyAsrLid.needsNewSession(VoiceTinyAsrLang.ZhHans, VoiceTinyAsrLang.ZhHans))
        assertTrue(VoiceTinyAsrLid.needsNewSession(VoiceTinyAsrLang.ZhHans, VoiceTinyAsrLang.En))
        assertTrue(VoiceTinyAsrLid.needsNewSession(VoiceTinyAsrLang.ZhHans, VoiceTinyAsrLang.ZhHant))
    }

    @Test
    fun detectedCodeMapsToTheRecognitionLanguage() {
        assertEquals(VoiceTinyAsrLang.Ja, VoiceTinyAsrLid.languageOf("ja", Locale.CHINA))
        assertEquals(VoiceTinyAsrLang.ZhHant, VoiceTinyAsrLid.languageOf("zh", Locale.TAIWAN))
        assertEquals(VoiceTinyAsrLang.Nb, VoiceTinyAsrLid.languageOf("no-Bokmål", Locale.CHINA))
        assertEquals(
            VoiceTinyAsrLang.Ja,
            VoiceTinyAsrLid.languageOf(VoiceTinyAsrLid.parse("ja\t0.9100")!!.code, Locale.US),
        )
    }
}
