/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import androidx.annotation.Keep
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.core.InputMethodEntry
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.prefs.EnglishInputMode
import org.fcitx.fcitx5.android.data.prefs.ManagedPreference
import org.fcitx.fcitx5.android.data.theme.Theme
import splitties.views.imageResource

/**
 * 日语九宫格。保存的布局仍是九键；当前输入法是日语时换成这套滑动假名。
 */
@SuppressLint("ViewConstructor")
class JapaneseFlickKeyboard(
    context: Context,
    theme: Theme,
) : BaseKeyboard(context, theme, Layout) {

    companion object {
        const val Name = "JapaneseFlick"

        val Layout: List<List<KeyDef>> = listOf(
            JapaneseFlick.rows[0].map { FlickKey(it) },
            JapaneseFlick.rows[1].map { FlickKey(it) },
            JapaneseFlick.rows[2].map { FlickKey(it) },
            listOf(
                FlickKey(JapaneseFlick.rows[3][0], modifier = true),
                FlickKey(JapaneseFlick.rows[3][1]),
                FlickKey(JapaneseFlick.rows[3][2]),
            ),
            listOf(
                LayoutSwitchKey(
                    "26键",
                    TextKeyboard.Name,
                    0.18f,
                    longPressTo = "",
                    altHint = "?123",
                ),
                LanguageKey(),
                SpaceKey(),
                BackspaceKey(0.16f),
                ReturnKey(0.16f),
            ),
        )
    }

    val backspace: ImageKeyView by lazy { findViewById(R.id.button_backspace) }
    val lang: ImageKeyView by lazy { findViewById(R.id.button_lang) }
    val space: TextKeyView by lazy { findViewById(R.id.button_space) }
    val `return`: ImageKeyView by lazy { findViewById(R.id.button_return) }

    private val showLangSwitchKey = AppPrefs.getInstance().keyboard.showLangSwitchKey

    @Keep
    private val showLangSwitchKeyListener = ManagedPreference.OnChangeListener<Boolean> { _, v ->
        updateLangSwitchKey(v)
    }

    private var lastIme: InputMethodEntry? = null

    @Keep
    private val onEnglishInputModeChange =
        ManagedPreference.OnChangeListener<EnglishInputMode> { _, _ ->
            lastIme?.let { updateSpaceBarLabel(it) }
        }

    init {
        updateLangSwitchKey(showLangSwitchKey.getValue())
        showLangSwitchKey.registerOnChangeListener(showLangSwitchKeyListener)
        AppPrefs.getInstance().hardwareKeyboard.englishInputMode
            .registerOnChangeListener(onEnglishInputModeChange)
    }

    override fun onAttach() {
        T9Session.setActive(false)
        JapaneseFlick.clear()
    }

    override fun onDetach() {
        JapaneseFlick.clear()
        super.onDetach()
    }

    override fun onReturnDrawableUpdate(returnDrawable: Int) {
        `return`.img.imageResource = returnDrawable
    }

    override fun onInputMethodUpdate(ime: InputMethodEntry) {
        lastIme = ime
        updateSpaceBarLabel(ime)
    }

    private fun updateSpaceBarLabel(ime: InputMethodEntry) {
        space.mainText.apply {
            text = EnglishInputMode.spaceBarLabel(context, ime)
            isSingleLine = true
            ellipsize = android.text.TextUtils.TruncateAt.END
            alpha = 0.85f
        }
    }

    private fun updateLangSwitchKey(visible: Boolean) {
        lang.visibility = if (visible) View.VISIBLE else View.GONE
    }
}
