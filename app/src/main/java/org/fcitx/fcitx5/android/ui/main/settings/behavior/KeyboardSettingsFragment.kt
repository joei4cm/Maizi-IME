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
        val hw = AppPrefs.getInstance().hardwareKeyboard
        val englishCat = PreferenceCategory(requireContext()).apply {
            key = "virtual_keyboard_english_input"
            title = getString(R.string.english_input_category)
            summary = getString(R.string.english_input_mode_summary)
            isIconSpaceReserved = false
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
        }
        modePref.setOnPreferenceChangeListener { _, newValue ->
            insertSpace.isVisible = newValue == EnglishInputMode.WordHint.name
            true
        }
        englishCat.addPreference(modePref)
        englishCat.addPreference(insertSpace)

        val panelCat = PreferenceCategory(requireContext()).apply {
            key = "virtual_keyboard_panels"
            title = getString(R.string.cat_keyboard_panels)
            isIconSpaceReserved = false
        }
        screen.addPreference(panelCat)
        panelCat.addPreference(
            linkPreference(
                "virtual_keyboard_custom_link",
                R.string.custom_keyboard,
                R.string.settings_summary_custom_keyboard,
                SettingsRoute.CustomKeyboard,
            )
        )
        panelCat.addPreference(
            linkPreference(
                "virtual_keyboard_panel_link",
                R.string.panel_cycle_settings,
                R.string.settings_summary_panel_cycle,
                SettingsRoute.PanelCycle,
            )
        )

        reorderCategories(
            screen,
            listOf(
                R.string.cat_keyboard_layout,
                R.string.cat_keyboard_size,
                R.string.cat_keyboard_swipe,
                R.string.cat_keyboard_space_lang,
                R.string.english_input_category,
                R.string.cat_keyboard_panels,
                R.string.cat_keyboard_feedback_vibration,
                R.string.cat_keyboard_feedback_sound,
            ),
        )
    }

    private fun linkPreference(
        key: String,
        title: Int,
        summary: Int,
        route: SettingsRoute,
    ): Preference = Preference(requireContext()).apply {
        this.key = key
        this.title = getString(title)
        this.summary = getString(summary)
        isIconSpaceReserved = false
        widgetLayoutResource = R.layout.preference_widget_chevron
        setOnPreferenceClickListener {
            navigateWithAnim(route)
            true
        }
    }

    /**
     * 屏幕键盘页先给布局和尺寸，振动与声音放在后面。
     * [ManagedPreferenceFragment] 按界面上的分类顺序生成页签。
     */
    private fun reorderCategories(screen: PreferenceScreen, titles: List<Int>) {
        val categories = ArrayList<PreferenceCategory>()
        for (i in 0 until screen.preferenceCount) {
            val pref = screen.getPreference(i)
            if (pref is PreferenceCategory) categories.add(pref)
        }
        val byTitle = categories.associateBy { it.title?.toString().orEmpty() }
        categories.forEach { screen.removePreference(it) }
        val placed = HashSet<String>()
        titles.forEach { titleRes ->
            val title = getString(titleRes)
            byTitle[title]?.let {
                screen.addPreference(it)
                placed.add(title)
            }
        }
        categories.forEach { cat ->
            val title = cat.title?.toString().orEmpty()
            if (title !in placed) screen.addPreference(cat)
        }
    }
}
