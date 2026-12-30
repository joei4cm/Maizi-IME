/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.input.bar.ui

import android.content.Context
import android.util.TypedValue
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import org.fcitx.fcitx5.android.data.theme.CandidateFont
import org.fcitx.fcitx5.android.data.theme.Theme
import splitties.dimensions.dp
import splitties.views.dsl.core.Ui
import splitties.views.dsl.core.horizontalLayout
import splitties.views.bottomPadding
import splitties.views.horizontalPadding
import splitties.views.topPadding

class ChipStripUi(override val ctx: Context, private val theme: Theme) : Ui {

    private val row = ctx.horizontalLayout {
        orientation = LinearLayout.HORIZONTAL
    }

    override val root = HorizontalScrollView(ctx).apply {
        isHorizontalScrollBarEnabled = false
        visibility = View.GONE
        // 芯片行压到刚好放下 13sp，避免候选栏上面再叠一条过高的空边。
        minimumHeight = ctx.dp(28)
        addView(
            row,
            android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    fun update(items: List<Pair<String, () -> Unit>>) {
        row.removeAllViews()
        if (items.isEmpty()) {
            root.visibility = View.GONE
            return
        }
        items.forEach { (label, click) ->
            row.addView(TextView(ctx).apply {
                text = label
                typeface = CandidateFont.uiTypeface(ctx)
                setTextColor(theme.candidateTextColor)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                horizontalPadding = ctx.dp(8)
                topPadding = ctx.dp(4)
                bottomPadding = ctx.dp(4)
                setOnClickListener { click() }
            })
        }
        root.visibility = View.VISIBLE
    }
}
