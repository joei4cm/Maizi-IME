/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.ui.main.settings.theme

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.theme.Theme
import org.fcitx.fcitx5.android.utils.rippleDrawable
import splitties.dimensions.dp
import splitties.views.backgroundColor
import splitties.views.dsl.constraintlayout.bottomOfParent
import splitties.views.dsl.constraintlayout.centerHorizontally
import splitties.views.dsl.constraintlayout.constraintLayout
import splitties.views.dsl.constraintlayout.endOfParent
import splitties.views.dsl.constraintlayout.lParams
import splitties.views.dsl.constraintlayout.rightOfParent
import splitties.views.dsl.constraintlayout.startOfParent
import splitties.views.dsl.constraintlayout.topOfParent
import splitties.views.dsl.core.Ui
import splitties.views.dsl.core.add
import splitties.views.dsl.core.imageView
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.core.verticalLayout
import splitties.views.dsl.core.view
import splitties.views.dsl.core.wrapContent
import splitties.views.imageDrawable
import splitties.views.imageResource
import splitties.views.setPaddingDp

class ThemeThumbnailUi(override val ctx: Context) : Ui {

    enum class State { Normal, Selected, LightMode, DarkMode }

    val bkg = imageView {
        scaleType = ImageView.ScaleType.CENTER_CROP
    }

    val bar = view(::View)

    val spaceBar = view(::View)

    val returnKey = view(::View)

    val checkMark = imageView {
        setPaddingDp(3, 3, 3, 3)
        scaleType = ImageView.ScaleType.FIT_CENTER
    }

    val editButton = imageView {
        setPaddingDp(8, 8, 8, 8)
        scaleType = ImageView.ScaleType.FIT_CENTER
        imageResource = R.drawable.ic_baseline_edit_24
    }

    val dynamicIcon = imageView {
        setPaddingDp(6, 6, 6, 6)
        scaleType = ImageView.ScaleType.FIT_CENTER
        imageResource = R.drawable.ic_baseline_auto_awesome_24
    }

    private val preview = constraintLayout {
        outlineProvider = ViewOutlineProvider.BACKGROUND
        clipToOutline = true
        background = GradientDrawable().apply {
            cornerRadius = ctx.dp(12f)
            setColor(ContextCompat.getColor(ctx, R.color.card_bg))
        }
        add(bkg, lParams(matchParent, matchParent))
        add(bar, lParams(matchParent, dp(12)) {
            topOfParent()
        })
        add(spaceBar, lParams(height = dp(8)) {
            centerHorizontally()
            bottomOfParent(dp(8))
            matchConstraintPercentWidth = 0.46f
        })
        add(returnKey, lParams(dp(12), dp(12)) {
            rightOfParent(dp(6))
            bottomOfParent(dp(6))
        })
        add(checkMark, lParams(dp(22), dp(22)) {
            topOfParent(dp(6))
            endOfParent(dp(6))
        })
        add(editButton, lParams(dp(32), dp(32)) {
            bottomOfParent()
            endOfParent()
        })
        add(dynamicIcon, lParams(dp(24), dp(24)) {
            topOfParent(dp(4))
            startOfParent(dp(4))
        })
    }

    private val title = TextView(ctx).apply {
        gravity = Gravity.CENTER
        textSize = 12f
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        setTextColor(ContextCompat.getColor(ctx, R.color.tab_text_default))
        setPadding(ctx.dp(4), ctx.dp(6), ctx.dp(4), 0)
    }

    override val root = verticalLayout {
        addView(preview, LinearLayout.LayoutParams(matchParent, 0, 1f))
        addView(title, LinearLayout.LayoutParams(matchParent, wrapContent))
    }

    fun setTheme(theme: Theme, titleText: String = theme.displayName(ctx)) {
        preview.foreground = rippleDrawable(theme.keyPressHighlightColor)
        bkg.imageDrawable = theme.backgroundDrawable()
        bar.backgroundColor = theme.barColor
        spaceBar.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = ctx.dp(2f)
            setColor(theme.spaceBarColor)
        }
        returnKey.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(theme.accentKeyBackgroundColor)
        }
        title.text = titleText
        val foregroundTint = ColorStateList.valueOf(theme.altKeyTextColor)
        editButton.apply {
            visibility = if (theme is Theme.Custom) View.VISIBLE else View.GONE
            background = rippleDrawable(theme.keyPressHighlightColor)
            imageTintList = foregroundTint
        }
        dynamicIcon.apply {
            visibility =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && theme is Theme.Monet) View.VISIBLE else View.GONE
            imageTintList = foregroundTint
        }
        checkMark.imageTintList = ColorStateList.valueOf(theme.accentKeyTextColor)
        checkMark.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(theme.accentKeyBackgroundColor)
        }
    }

    fun setChecked(checked: Boolean) {
        setChecked(if (checked) State.Selected else State.Normal)
    }

    fun setChecked(state: State) {
        checkMark.isVisible = state != State.Normal
        checkMark.imageResource = when (state) {
            State.Normal -> 0
            State.Selected -> R.drawable.ic_baseline_check_24
            State.LightMode -> R.drawable.ic_baseline_light_mode_24
            State.DarkMode -> R.drawable.ic_baseline_dark_mode_24
        }
        val stroke = ContextCompat.getColor(
            ctx,
            if (state == State.Normal) R.color.card_stroke else R.color.tab_text_selected,
        )
        preview.background = GradientDrawable().apply {
            cornerRadius = ctx.dp(12f)
            setColor(ContextCompat.getColor(ctx, R.color.card_bg))
            setStroke(ctx.dp(if (state == State.Normal) 1 else 2), stroke)
        }
        preview.clipToOutline = true
    }
}
