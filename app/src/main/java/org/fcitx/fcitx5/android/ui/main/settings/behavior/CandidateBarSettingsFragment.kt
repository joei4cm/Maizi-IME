/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2025-2026 Fcitx5 for Android Contributors
 */

package org.fcitx.fcitx5.android.ui.main.settings.behavior

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.activityViewModels
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceScreen
import androidx.preference.SwitchPreference
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.pinyin.ContactsDictionary
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.prefs.ManagedPreferenceFragment
import org.fcitx.fcitx5.android.data.theme.CandidateFont
import org.fcitx.fcitx5.android.ui.main.MainViewModel
import org.fcitx.fcitx5.android.ui.main.settings.SettingsRoute
import org.fcitx.fcitx5.android.utils.navigateWithAnim

class CandidateBarSettingsFragment : ManagedPreferenceFragment(AppPrefs.getInstance().candidateBar) {

    private val viewModel: MainViewModel by activityViewModels()
    private var fontStatusPref: Preference? = null

    private val fontPicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            CandidateFont.import(requireContext(), uri)
            refreshFontStatus()
        }
    }

    private fun refreshFontStatus() {
        val pref = fontStatusPref ?: return
        pref.summary = when {
            CandidateFont.isImported(requireContext()) ->
                getString(R.string.candidate_font_status_imported)
            CandidateFont.isBundledReady(requireContext()) ->
                getString(R.string.candidate_font_status_bundled)
            else ->
                getString(R.string.candidate_font_status_missing)
        }
    }

    override fun onPreferenceUiCreated(screen: PreferenceScreen) {
        val ctx = preferenceManager.context
        val bar = AppPrefs.getInstance().candidateBar
        val fontStatus = Preference(ctx).apply {
            key = "candidate_font_status"
            title = getString(R.string.candidate_font_status)
            isIconSpaceReserved = false
            isSingleLineTitle = false
            isSelectable = false
            isPersistent = false
        }
        fontStatusPref = fontStatus
        refreshFontStatus()
        val fontCat = PreferenceCategory(ctx).apply {
            key = "candidate_font_category"
            title = getString(R.string.cat_candidate_bar_font)
            isIconSpaceReserved = false
        }
        screen.addPreference(fontCat)
        fontCat.addPreference(fontStatus)
        fontCat.addPreference(Preference(ctx).apply {
            key = "candidate_font_import"
            title = getString(R.string.candidate_font_import)
            summary = getString(R.string.candidate_font_import_summary)
            isIconSpaceReserved = false
            setOnPreferenceClickListener {
                fontPicker.launch(arrayOf("font/ttf", "font/otf", "application/font-sfnt", "*/*"))
                true
            }
        })
        fontCat.addPreference(Preference(ctx).apply {
            key = "candidate_font_clear"
            title = getString(R.string.candidate_font_clear)
            summary = getString(R.string.candidate_font_clear_summary)
            isIconSpaceReserved = false
            setOnPreferenceClickListener {
                CandidateFont.clear(requireContext())
                refreshFontStatus()
                true
            }
        })
        val windowCat = PreferenceCategory(ctx).apply {
            key = "candidate_window_category"
            title = getString(R.string.candidates_window)
            isIconSpaceReserved = false
        }
        screen.addPreference(windowCat)
        windowCat.addPreference(Preference(ctx).apply {
            key = "candidate_window_link"
            title = getString(R.string.candidates_window)
            summary = getString(R.string.settings_summary_candidates_window)
            isIconSpaceReserved = false
            widgetLayoutResource = R.layout.preference_widget_chevron
            setOnPreferenceClickListener {
                navigateWithAnim(SettingsRoute.CandidatesWindow)
                true
            }
        })
        screen.findPreference<SwitchPreference>(bar.contactsDictionary.key)?.setOnPreferenceChangeListener { _, newValue ->
            if (newValue == true) {
                if (requireContext().checkSelfPermission(Manifest.permission.READ_CONTACTS) !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    org.fcitx.fcitx5.android.utils.AppUtil.launchMainToContactsPermission(requireContext())
                } else {
                    ContactsDictionary.maybeSync(requireContext(), viewModel.fcitx, force = true)
                }
            } else {
                ContactsDictionary.clear(requireContext(), viewModel.fcitx)
            }
            true
        }
    }
}
