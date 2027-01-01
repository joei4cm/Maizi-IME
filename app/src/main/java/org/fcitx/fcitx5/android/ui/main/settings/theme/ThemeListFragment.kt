/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.theme

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.Keep
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.theme.Theme
import org.fcitx.fcitx5.android.data.theme.ThemeFamilies
import org.fcitx.fcitx5.android.data.theme.ThemeFilesManager
import org.fcitx.fcitx5.android.data.theme.ThemeManager
import org.fcitx.fcitx5.android.data.theme.ThemeMonet
import org.fcitx.fcitx5.android.ui.common.withLoadingDialog
import org.fcitx.fcitx5.android.utils.applyNavBarInsetsBottomPadding
import org.fcitx.fcitx5.android.utils.importErrorDialog
import org.fcitx.fcitx5.android.utils.queryFileName
import org.fcitx.fcitx5.android.utils.toast
import splitties.dimensions.dp
import splitties.resources.styledColor
import java.util.UUID

class ThemeListFragment : Fragment() {

    private lateinit var imageLauncher: ActivityResultLauncher<Pair<Theme.Custom?, Boolean>>

    private lateinit var importLauncher: ActivityResultLauncher<String>

    private lateinit var exportLauncher: ActivityResultLauncher<String>

    private lateinit var themeListAdapter: ThemeListAdapter

    private lateinit var followSystemSwitch: SwitchCompat

    private var followSystemDayNightTheme by ThemeManager.prefs.followSystemDayNightTheme

    private var beingExported: Theme.Custom? = null

    @Keep
    private val onThemeChangeListener = ThemeManager.OnThemeChangeListener {
        lifecycleScope.launch {
            updateSelectedThemes(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        imageLauncher = registerForActivityResult(CustomThemeActivity.Contract()) { result ->
            if (result == null) return@registerForActivityResult
            when (result) {
                is CustomThemeActivity.BackgroundResult.Created -> {
                    val theme = result.theme
                    themeListAdapter.prependChoice(
                        ThemeChoice(theme.name, theme, theme.displayName(requireContext()))
                    )
                    ThemeManager.saveTheme(theme)
                    if (!followSystemDayNightTheme) {
                        ThemeManager.setNormalModeTheme(theme)
                    }
                }
                is CustomThemeActivity.BackgroundResult.Deleted -> {
                    val name = result.name
                    themeListAdapter.removeChoice(name)
                    ThemeManager.deleteTheme(name)
                }
                is CustomThemeActivity.BackgroundResult.Updated -> {
                    val theme = result.theme
                    themeListAdapter.replaceChoice(
                        ThemeChoice(theme.name, theme, theme.displayName(requireContext()))
                    )
                    ThemeManager.saveTheme(theme)
                }
            }
        }
        importLauncher =
            registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                if (uri == null) return@registerForActivityResult
                val ctx = requireContext()
                val cr = ctx.contentResolver
                lifecycleScope.withLoadingDialog(ctx) {
                    val name = cr.queryFileName(uri) ?: return@withLoadingDialog
                    val ext = name.substringAfterLast('.')
                    if (ext != "zip") {
                        ctx.importErrorDialog(R.string.exception_theme_filename, ext)
                        return@withLoadingDialog
                    }
                    try {
                        val (newCreated, theme, migrated) = withContext(Dispatchers.IO) {
                            val inputStream = cr.openInputStream(uri)!!
                            ThemeFilesManager.importTheme(inputStream).getOrThrow()
                        }
                        ThemeManager.refreshThemes()
                        val choice = ThemeChoice(theme.name, theme, theme.displayName(ctx))
                        if (newCreated) {
                            themeListAdapter.prependChoice(choice)
                        } else {
                            themeListAdapter.replaceChoice(choice)
                        }
                        if (migrated) {
                            ctx.toast(R.string.theme_migrated)
                        }
                    } catch (e: Exception) {
                        ctx.importErrorDialog(e)
                    }
                }
            }
        exportLauncher =
            registerForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
                if (uri == null) return@registerForActivityResult
                val ctx = requireContext()
                val exported = beingExported ?: return@registerForActivityResult
                beingExported = null
                lifecycleScope.withLoadingDialog(requireContext()) {
                    try {
                        withContext(Dispatchers.IO) {
                            val outputStream = ctx.contentResolver.openOutputStream(uri)!!
                            ThemeFilesManager.exportTheme(exported, outputStream).getOrThrow()
                        }
                    } catch (e: Exception) {
                        ctx.toast(e)
                    }
                }
            }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        themeListAdapter = object : ThemeListAdapter() {
            override fun onAddNewTheme() = addTheme()
            override fun onSelectTheme(choice: ThemeChoice) = selectTheme(choice)
            override fun onEditTheme(theme: Theme.Custom) = editTheme(theme)
            override fun onExportTheme(theme: Theme.Custom) = exportTheme(theme)
        }
        ThemeManager.refreshThemes()
        reloadChoices()
        updateSelectedThemes()
        ThemeManager.addOnChangedListener(onThemeChangeListener)

        val ctx = requireContext()
        followSystemSwitch = SwitchCompat(ctx).apply {
            id = View.generateViewId()
            text = ctx.getString(R.string.follow_system_day_night_theme)
            isChecked = followSystemDayNightTheme
            setPadding(ctx.dp(16), ctx.dp(14), ctx.dp(16), ctx.dp(2))
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            setTextColor(ContextCompat.getColor(ctx, R.color.tab_text_default))
            setOnCheckedChangeListener { _, checked ->
                if (followSystemDayNightTheme == checked) return@setOnCheckedChangeListener
                followSystemDayNightTheme = checked
                if (checked) {
                    // Gboard-like: day/night use Material You (Monet) from the system palette.
                    ThemeManager.prefs.lightModeTheme.setValue(ThemeMonet.getLight())
                    ThemeManager.prefs.darkModeTheme.setValue(ThemeMonet.getDark())
                }
                reloadChoices()
                updateSelectedThemes()
            }
        }
        val followSummary = TextView(ctx).apply {
            text = ctx.getString(R.string.follow_system_day_night_theme_summary)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(ctx.styledColor(android.R.attr.textColorSecondary))
            setPadding(ctx.dp(16), 0, ctx.dp(16), ctx.dp(14))
        }
        val followCard = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = ctx.dp(14f)
                setColor(ContextCompat.getColor(ctx, R.color.card_bg))
                setStroke(ctx.dp(1), ContextCompat.getColor(ctx, R.color.card_stroke))
            }
            addView(followSystemSwitch)
            addView(followSummary)
        }

        val list = ResponsiveThemeListView(ctx).apply {
            adapter = themeListAdapter
            applyNavBarInsetsBottomPadding()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
        }

        return LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(ctx, R.color.settings_page_bg))
            setPadding(0, ctx.dp(8), 0, 0)
            addView(
                followCard,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply {
                    marginStart = ctx.dp(16)
                    marginEnd = ctx.dp(16)
                    bottomMargin = ctx.dp(4)
                },
            )
            addView(list)
        }
    }

    override fun onResume() {
        super.onResume()
        if (::followSystemSwitch.isInitialized &&
            followSystemSwitch.isChecked != followSystemDayNightTheme
        ) {
            followSystemSwitch.isChecked = followSystemDayNightTheme
            reloadChoices()
            updateSelectedThemes()
        }
    }

    private fun reloadChoices() {
        if (!::themeListAdapter.isInitialized) return
        themeListAdapter.setChoices(buildChoices())
    }

    private fun buildChoices(): List<ThemeChoice> {
        val ctx = requireContext()
        val all = ThemeManager.getAllThemes()
        if (!followSystemDayNightTheme) {
            return all.map { theme ->
                ThemeChoice(theme.name, theme, theme.displayName(ctx))
            }
        }
        val dark = ThemeManager.activeTheme.isDark
        val byName = all.associateBy { it.name }
        val choices = mutableListOf<ThemeChoice>()
        for (pair in ThemeFamilies.paired) {
            val light = byName[pair.light] ?: continue
            val night = byName[pair.dark] ?: continue
            choices += ThemeChoice(
                id = pair.id,
                preview = if (dark) night else light,
                title = themeFamilyName(ctx, pair.id),
                light = light,
                dark = night,
            )
        }
        all.filter { theme ->
            theme is Theme.Custom || ThemeFamilies.pairingOf(theme.name) == null
        }.forEach { theme ->
            choices += ThemeChoice(theme.name, theme, theme.displayName(ctx))
        }
        return choices
    }

    private fun updateSelectedThemes(activeTheme: Theme? = null) {
        val active = activeTheme ?: ThemeManager.activeTheme
        val selected = mutableSetOf<String>()
        if (followSystemDayNightTheme) {
            val light = ThemeManager.prefs.lightModeTheme.getValue()
            val dark = ThemeManager.prefs.darkModeTheme.getValue()
            val matched = ThemeFamilies.matchingPair(light.name, dark.name)
            if (matched != null) {
                selected += matched.id
            } else {
                ThemeFamilies.pairingOf(light.name)?.let { selected += it.id }
                ThemeFamilies.pairingOf(dark.name)?.let { selected += it.id }
                if (ThemeFamilies.pairingOf(light.name) == null) selected += light.name
                if (ThemeFamilies.pairingOf(dark.name) == null) selected += dark.name
            }
            reloadChoices()
        } else {
            selected += active.name
        }
        themeListAdapter.setSelectedIds(selected)
    }

    private fun addTheme() {
        val ctx = requireContext()
        val actions = arrayOf(
            getString(R.string.choose_image),
            getString(R.string.blank_color_theme),
            getString(R.string.import_from_file),
            getString(R.string.duplicate_builtin_theme)
        )
        AlertDialog.Builder(ctx)
            .setTitle(R.string.new_theme)
            .setNegativeButton(android.R.string.cancel, null)
            .setItems(actions) { _, i ->
                when (i) {
                    0 -> imageLauncher.launch(Pair(null, false))
                    1 -> imageLauncher.launch(Pair(null, true))
                    2 -> importLauncher.launch("application/zip")
                    3 -> {
                        val view = ResponsiveThemeListView(ctx).apply {
                            // force AlertDialog's customPanel to grow
                            minimumHeight = Int.MAX_VALUE
                        }
                        val dialog = AlertDialog.Builder(ctx)
                            .setTitle(getString(R.string.duplicate_builtin_theme).removeSuffix("…"))
                            .setNegativeButton(android.R.string.cancel, null)
                            .setView(view)
                            .create()
                        view.adapter = object :
                            SimpleThemeListAdapter<Theme.Builtin>(ThemeManager.BuiltinThemes) {
                            override fun onClick(theme: Theme.Builtin) {
                                val newTheme =
                                    theme.deriveCustomNoBackground(UUID.randomUUID().toString())
                                themeListAdapter.prependChoice(
                                    ThemeChoice(newTheme.name, newTheme, newTheme.displayName(ctx))
                                )
                                ThemeManager.saveTheme(newTheme)
                                dialog.dismiss()
                            }
                        }
                        dialog.show()
                    }
                }
            }
            .show()
    }

    private fun selectTheme(choice: ThemeChoice) {
        if (followSystemDayNightTheme) {
            val light = choice.light
            val dark = choice.dark
            if (light != null && dark != null) {
                ThemeManager.prefs.lightModeTheme.setValue(light)
                ThemeManager.prefs.darkModeTheme.setValue(dark)
                requireContext().toast(
                    if (choice.id == "system") R.string.theme_applied_system_colors
                    else R.string.theme_applied_family
                )
            } else {
                // A single look has no pair: use it for both day and night.
                ThemeManager.prefs.lightModeTheme.setValue(choice.preview)
                ThemeManager.prefs.darkModeTheme.setValue(choice.preview)
                requireContext().toast(R.string.theme_applied_family)
            }
            updateSelectedThemes()
            return
        }
        ThemeManager.setNormalModeTheme(choice.preview)
    }

    private fun editTheme(theme: Theme.Custom) {
        imageLauncher.launch(Pair(theme, false))
    }

    private fun exportTheme(theme: Theme.Custom) {
        beingExported = theme
        exportLauncher.launch(theme.name + ".zip")
    }

    override fun onDestroy() {
        ThemeManager.removeOnChangedListener(onThemeChangeListener)
        super.onDestroy()
    }
}
