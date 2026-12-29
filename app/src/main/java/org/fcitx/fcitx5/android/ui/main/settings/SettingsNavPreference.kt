/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings

import android.content.Context
import android.content.res.ColorStateList
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import org.fcitx.fcitx5.android.R

/** Settings home row with a tinted icon well and an optional chevron. */
class SettingsNavPreference(
    context: Context,
    private val showChevron: Boolean = true,
) : Preference(context) {

    init {
        layoutResource = R.layout.preference_nav
        if (showChevron) {
            widgetLayoutResource = R.layout.preference_widget_chevron
        }
        isIconSpaceReserved = false
        isSingleLineTitle = true
    }

    override fun setIcon(iconResId: Int) {
        isIconSpaceReserved = iconResId != 0
        super.setIcon(iconResId)
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        val iconView = holder.findViewById(android.R.id.icon) as? ImageView ?: return
        if (iconView.visibility != ImageView.VISIBLE) return
        val density = context.resources.displayMetrics.density
        val size = (32 * density).toInt()
        val pad = (6 * density).toInt()
        iconView.layoutParams = iconView.layoutParams.apply {
            width = size
            height = size
        }
        iconView.setPadding(pad, pad, pad, pad)
        iconView.background = ContextCompat.getDrawable(context, R.drawable.settings_icon_well)
        iconView.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(context, R.color.settings_icon)
        )
    }
}
