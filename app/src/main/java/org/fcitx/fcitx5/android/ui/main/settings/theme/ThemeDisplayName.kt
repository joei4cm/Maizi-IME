/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.theme

import android.content.Context
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.theme.Theme

/** 主题列表上的名字。内置主题用可读名称，自定义主题保留用户起的名字。 */
fun Theme.displayName(context: Context): String {
    val res = when (name) {
        "WeChatLight" -> R.string.theme_name_wechat_light
        "WeChatDark" -> R.string.theme_name_wechat_dark
        "MaterialLight" -> R.string.theme_name_material_light
        "MaterialDark" -> R.string.theme_name_material_dark
        "PixelLight" -> R.string.theme_name_pixel_light
        "PixelDark" -> R.string.theme_name_pixel_dark
        "NordLight" -> R.string.theme_name_nord_light
        "NordDark" -> R.string.theme_name_nord_dark
        "DeepBlue" -> R.string.theme_name_deep_blue
        "Monokai" -> R.string.theme_name_monokai
        "AMOLEDBlack" -> R.string.theme_name_amoled
        "MonetLight" -> R.string.theme_name_monet_light
        "MonetDark" -> R.string.theme_name_monet_dark
        "IosLight" -> R.string.theme_name_ios_light
        "IosDark" -> R.string.theme_name_ios_dark
        "IosBlueLight" -> R.string.theme_name_ios_blue_light
        "IosBlueDark" -> R.string.theme_name_ios_blue_dark
        "IosPaperLight" -> R.string.theme_name_ios_paper_light
        "IosPaperDark" -> R.string.theme_name_ios_paper_dark
        else -> 0
    }
    return if (res != 0) context.getString(res) else name.substringBefore('#')
}

/** 跟随系统时只显示主题名，不拆成浅色和深色。 */
fun themeFamilyName(context: Context, familyId: String): String {
    val res = when (familyId) {
        "system" -> R.string.theme_family_system
        "ios" -> R.string.theme_family_ios
        "ios_blue" -> R.string.theme_family_ios_blue
        "ios_paper" -> R.string.theme_family_ios_paper
        "wechat" -> R.string.theme_family_wechat
        "material" -> R.string.theme_family_material
        "pixel" -> R.string.theme_family_pixel
        "nord" -> R.string.theme_family_nord
        else -> 0
    }
    return if (res != 0) context.getString(res) else familyId
}
