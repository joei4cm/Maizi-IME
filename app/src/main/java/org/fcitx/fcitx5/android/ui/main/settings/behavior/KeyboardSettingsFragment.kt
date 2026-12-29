/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.behavior

import androidx.preference.DropDownPreference
import androidx.preference.ListPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import androidx.preference.SwitchPreference
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.prefs.EnglishInputMode
import org.fcitx.fcitx5.android.data.prefs.ManagedPreferenceFragment
import org.fcitx.fcitx5.android.ui.main.settings.SettingsRoute
import org.fcitx.fcitx5.android.utils.navigateWithAnim

/** 虚拟键盘设置。语音相关项已迁到 [VoiceSettingsFragment]。 */
class KeyboardSettingsFragment : ManagedPreferenceFragment(AppPrefs.getInstance().keyboard) {

    override fun onPreferenceUiCreated(screen: PreferenceScreen) {
        // 高度在「尺寸」分类里；主题单独成页，这里加入口方便从虚拟键盘设置跳转。
        val theme = Preference(requireContext()).apply {
            key = "virtual_keyboard_theme_link"
            title = getString(R.string.theme)
            summary = getString(R.string.virtual_keyboard_theme_summary)
            isIconSpaceReserved = false
            widgetLayoutResource = R.layout.preference_widget_chevron
            order = -100
            setOnPreferenceClickListener {
                navigateWithAnim(SettingsRoute.Theme)
                true
            }
        }
        screen.addPreference(theme)
        screen.addPreference(linkPreference(
            "virtual_keyboard_custom_link",
            R.string.custom_keyboard,
            R.string.settings_summary_custom_keyboard,
            SettingsRoute.CustomKeyboard,
            -99,
        ))
        screen.addPreference(linkPreference(
            "virtual_keyboard_panel_link",
            R.string.panel_cycle_settings,
            R.string.settings_summary_panel_cycle,
            SettingsRoute.PanelCycle,
            -98,
        ))
        screen.addPreference(linkPreference(
            "virtual_keyboard_effects_link",
            R.string.input_effects,
            R.string.settings_summary_effects,
            SettingsRoute.Effects,
            -97,
        ))

        val hw = AppPrefs.getInstance().hardwareKeyboard
        val englishCat = PreferenceCategory(requireContext()).apply {
            key = "virtual_keyboard_english_input"
            title = getString(R.string.english_input_category)
            summary = getString(R.string.english_input_mode_summary)
            isIconSpaceReserved = false
            order = -90
        }
        screen.addPreference(englishCat)

        val modes = EnglishInputMode.entries
        // DropDown：主列表内联展开，避免被读成只读状态行。
        val modePref = DropDownPreference(requireContext()).apply {
            key = hw.englishInputMode.key
            title = getString(R.string.english_input_mode)
            setDefaultValue(hw.englishInputMode.defaultValue.name)
            entries = modes.map { getString(it.stringRes) }.toTypedArray()
            entryValues = modes.map { it.name }.toTypedArray()
            value = hw.englishInputMode.getValue().name
            summaryProvider = ListPreference.SimpleSummaryProvider.getInstance()
            isIconSpaceReserved = false
            isSingleLineTitle = false
            order = -89
        }
        val insertSpace = SwitchPreference(requireContext()).apply {
            key = hw.englishInsertSpace.key
            title = getString(R.string.hw_english_insert_space)
            summary = getString(R.string.hw_english_insert_space_summary)
            setDefaultValue(hw.englishInsertSpace.defaultValue)
            isChecked = hw.englishInsertSpace.getValue()
            isIconSpaceReserved = false
            isSingleLineTitle = false
            isVisible = hw.englishInputMode.getValue() == EnglishInputMode.WordHint
            order = -88
        }
        modePref.setOnPreferenceChangeListener { _, newValue ->
            insertSpace.isVisible = newValue == EnglishInputMode.WordHint.name
            true
        }
        englishCat.addPreference(modePref)
        englishCat.addPreference(insertSpace)
    }

    private fun linkPreference(
        key: String,
        title: Int,
        summary: Int,
        route: SettingsRoute,
        order: Int,
    ): Preference = Preference(requireContext()).apply {
        this.key = key
        this.title = getString(title)
        this.summary = getString(summary)
        isIconSpaceReserved = false
        widgetLayoutResource = R.layout.preference_widget_chevron
        this.order = order
        setOnPreferenceClickListener {
            navigateWithAnim(route)
            true
        }
    }
}
