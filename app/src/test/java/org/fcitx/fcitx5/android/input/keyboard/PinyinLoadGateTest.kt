/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinyinLoadGateTest {

    @Test
    fun keyboardStaysLockedUntilFcitxIsReady() {
        assertTrue(PinyinLoadGate.shouldLock(false, "pinyin", false, false))
        assertTrue(PinyinLoadGate.shouldLock(false, "keyboard-us", false, false))
    }

    @Test
    fun englishUnlocksOnceFcitxIsReady() {
        assertFalse(PinyinLoadGate.shouldLock(true, "keyboard-us", true, true))
    }

    @Test
    fun fcitxPinyinUnlocksWhenReady() {
        assertFalse(PinyinLoadGate.shouldLock(true, "pinyin", false, false))
    }

    @Test
    fun rimeStaysLockedDuringMaintenance() {
        assertTrue(PinyinLoadGate.shouldLock(true, "rime", false, true))
        assertTrue(PinyinLoadGate.shouldLock(true, "rime", true, false))
        assertFalse(PinyinLoadGate.shouldLock(true, "rime", false, false))
    }
}
