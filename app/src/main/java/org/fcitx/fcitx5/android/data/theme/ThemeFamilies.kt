/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.theme

/**
 * Built-in themes that ship as a light/dark pair. Follow-system shows one name
 * and swaps the pair with the system appearance.
 */
object ThemeFamilies {

    data class Pairing(
        val id: String,
        val light: String,
        val dark: String,
    )

    val paired = listOf(
        Pairing("system", "MonetLight", "MonetDark"),
        Pairing("ios", "IosLight", "IosDark"),
        Pairing("ios_blue", "IosBlueLight", "IosBlueDark"),
        Pairing("ios_paper", "IosPaperLight", "IosPaperDark"),
        Pairing("wechat", "WeChatLight", "WeChatDark"),
        Pairing("material", "MaterialLight", "MaterialDark"),
        Pairing("pixel", "PixelLight", "PixelDark"),
        Pairing("nord", "NordLight", "NordDark"),
    )

    fun pairingOf(themeName: String): Pairing? =
        paired.find { it.light == themeName || it.dark == themeName }

    fun matchingPair(lightName: String, darkName: String): Pairing? =
        paired.find { it.light == lightName && it.dark == darkName }
}
