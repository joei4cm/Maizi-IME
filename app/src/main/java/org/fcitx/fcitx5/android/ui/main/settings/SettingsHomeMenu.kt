/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings

/**
 * 设置首页的分组与入口顺序。按使用频率和任务来排：先改怎么打字，再改键盘和候选，
 * 外观与辅助输入随后，装插件、备份这类少用项放在系统。
 */
object SettingsHomeMenu {

    enum class Group {
        Typing,
        Keyboard,
        Candidates,
        Appearance,
        Assist,
        System,
        About,
    }

    enum class Item {
        PinyinEngine,
        InputMethods,
        Dictionary,
        QuickPhrase,
        VirtualKeyboard,
        HardwareKeyboard,
        ShortcutKeys,
        CandidateBar,
        CandidatesWindow,
        Theme,
        Effects,
        Symbol,
        Voice,
        Translation,
        Clipboard,
        Plugin,
        Advanced,
        UserManual,
        CheckUpdate,
        About,
        Changelog,
    }

    data class Spec(
        val group: Group,
        val items: List<Item>,
    )

    val groups: List<Spec> = listOf(
        Spec(
            Group.Typing,
            listOf(Item.PinyinEngine, Item.InputMethods, Item.Dictionary, Item.QuickPhrase),
        ),
        Spec(
            Group.Keyboard,
            listOf(Item.VirtualKeyboard, Item.HardwareKeyboard, Item.ShortcutKeys),
        ),
        Spec(
            Group.Candidates,
            listOf(Item.CandidateBar, Item.CandidatesWindow),
        ),
        Spec(
            Group.Appearance,
            listOf(Item.Theme, Item.Effects, Item.Symbol),
        ),
        Spec(
            Group.Assist,
            listOf(Item.Voice, Item.Translation, Item.Clipboard),
        ),
        Spec(
            Group.System,
            listOf(Item.Plugin, Item.Advanced),
        ),
        Spec(
            Group.About,
            listOf(Item.UserManual, Item.CheckUpdate, Item.About, Item.Changelog),
        ),
    )
}
