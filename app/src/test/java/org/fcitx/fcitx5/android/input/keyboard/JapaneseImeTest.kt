/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.fcitx.fcitx5.android.core.RawConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JapaneseImeTest {

    @Test
    fun phoneDefaultsTurnOnPredictionAndShowCandidatesOnFirstConvert() {
        val cfg = RawConfig(
            arrayOf(
                RawConfig(
                    "General",
                    arrayOf(
                        RawConfig(JapaneseIme.PREDICT_ON_INPUT, "False"),
                        RawConfig(JapaneseIme.TRIGGERS_TO_SHOW_CANDIDATES, "2"),
                        RawConfig("PageSize", "10"),
                    )
                )
            )
        )
        assertTrue(JapaneseIme.applyPhoneDefaults(cfg))
        val general = cfg["General"]
        assertEquals("True", general[JapaneseIme.PREDICT_ON_INPUT].value)
        assertEquals("1", general[JapaneseIme.TRIGGERS_TO_SHOW_CANDIDATES].value)
        assertEquals("10", general["PageSize"].value)
    }

    @Test
    fun phoneDefaultsLeaveAlreadyAppliedConfigAlone() {
        val cfg = RawConfig(
            arrayOf(
                RawConfig(
                    "General",
                    arrayOf(
                        RawConfig(JapaneseIme.PREDICT_ON_INPUT, "True"),
                        RawConfig(JapaneseIme.TRIGGERS_TO_SHOW_CANDIDATES, "1"),
                    )
                )
            )
        )
        assertFalse(JapaneseIme.applyPhoneDefaults(cfg))
        assertEquals("True", cfg["General"][JapaneseIme.PREDICT_ON_INPUT].value)
        assertEquals("1", cfg["General"][JapaneseIme.TRIGGERS_TO_SHOW_CANDIDATES].value)
    }

    @Test
    fun missingGeneralDoesNotInventAConfigTree() {
        val cfg = RawConfig(arrayOf(RawConfig("Key", arrayOf())))
        assertFalse(JapaneseIme.applyPhoneDefaults(cfg))
        assertEquals(null, cfg.findByName("General"))
    }
}
