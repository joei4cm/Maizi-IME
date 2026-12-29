/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.ui.common

import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceGroupAdapter
import androidx.recyclerview.widget.RecyclerView
import org.fcitx.fcitx5.android.R

/** Hairline between rows that share a card. Category headers and the last row of a group stay clean. */
class SettingsRowDivider(parent: RecyclerView) : RecyclerView.ItemDecoration() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(parent.context, R.color.card_stroke)
        strokeWidth = parent.resources.displayMetrics.density
    }

    private val endInset = (16 * parent.resources.displayMetrics.density)

    override fun onDrawOver(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val adapter = parent.adapter as? PreferenceGroupAdapter ?: return
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            val pos = parent.getChildAdapterPosition(child)
            if (pos == RecyclerView.NO_POSITION) continue
            if (adapter.getItem(pos) is PreferenceCategory) continue
            val last = pos == adapter.itemCount - 1 || adapter.getItem(pos + 1) is PreferenceCategory
            if (last) continue
            val title = child.findViewById<View>(android.R.id.title)
            val start = child.left + (title?.left ?: child.paddingLeft).toFloat()
            val end = child.right - endInset
            val y = child.bottom + child.translationY
            c.drawLine(start, y, end, y, paint)
        }
    }
}
