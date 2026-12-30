/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.theme

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewOutlineProvider
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.utils.rippleDrawable
import splitties.dimensions.dp
import splitties.resources.drawable
import splitties.views.dsl.core.Ui
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.core.verticalLayout
import splitties.views.dsl.core.wrapContent
import splitties.views.imageDrawable

class NewThemeEntryUi(override val ctx: Context) : Ui {
    private val icon = imageView {
        imageDrawable = ctx.drawable(R.drawable.ic_baseline_plus_24)!!.apply {
            setTint(ContextCompat.getColor(ctx, R.color.settings_icon))
        }
    }

    private val card = LinearLayout(ctx).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        outlineProvider = ViewOutlineProvider.BACKGROUND
        clipToOutline = true
        background = GradientDrawable().apply {
            cornerRadius = ctx.dp(12f)
            setColor(ContextCompat.getColor(ctx, R.color.settings_icon_well))
            setStroke(ctx.dp(1), ContextCompat.getColor(ctx, R.color.card_stroke))
        }
        addView(icon, LinearLayout.LayoutParams(ctx.dp(28), ctx.dp(28)))
    }

    private val title = TextView(ctx).apply {
        setText(R.string.new_theme)
        gravity = Gravity.CENTER
        textSize = 12f
        setTextColor(ContextCompat.getColor(ctx, R.color.tab_text_default))
        setPadding(ctx.dp(4), ctx.dp(6), ctx.dp(4), 0)
    }

    override val root = verticalLayout {
        foreground = rippleDrawable(ContextCompat.getColor(ctx, R.color.settings_icon))
        addView(card, LinearLayout.LayoutParams(matchParent, 0, 1f))
        addView(title, LinearLayout.LayoutParams(matchParent, wrapContent))
    }
}
