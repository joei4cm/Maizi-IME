/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android

import org.fcitx.fcitx5.android.data.theme.ThemeFamilies
import org.fcitx.fcitx5.android.data.theme.ThemePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ThemeFamiliesTest {

    @Test
    fun pairedThemesExistAndStayOnOppositeSides() {
        val builtins = listOf(
            ThemePreset.IosLight,
            ThemePreset.IosDark,
            ThemePreset.IosBlueLight,
            ThemePreset.IosBlueDark,
            ThemePreset.IosPaperLight,
            ThemePreset.IosPaperDark,
            ThemePreset.WeChatLight,
            ThemePreset.WeChatDark,
            ThemePreset.MaterialLight,
            ThemePreset.MaterialDark,
            ThemePreset.PixelLight,
            ThemePreset.PixelDark,
            ThemePreset.NordLight,
            ThemePreset.NordDark,
        ).associateBy { it.name }
        for (pair in ThemeFamilies.paired) {
            if (pair.id == "system") continue
            val light = builtins[pair.light]
            val dark = builtins[pair.dark]
            assertNotNull(pair.light, light)
            assertNotNull(pair.dark, dark)
            assertEquals(false, light!!.isDark)
            assertEquals(true, dark!!.isDark)
        }
    }

    @Test
    fun unpairedThemesStaySingle() {
        assertNull(ThemeFamilies.pairingOf(ThemePreset.DeepBlue.name))
        assertNull(ThemeFamilies.pairingOf(ThemePreset.Monokai.name))
        assertNull(ThemeFamilies.pairingOf(ThemePreset.AMOLEDBlack.name))
        assertEquals("ios", ThemeFamilies.pairingOf("IosDark")?.id)
        assertEquals(
            "wechat",
            ThemeFamilies.matchingPair("WeChatLight", "WeChatDark")?.id,
        )
        assertNull(ThemeFamilies.matchingPair("WeChatLight", "PixelDark"))
    }
}
