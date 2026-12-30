/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2021-2026 Fcitx5 for Android Contributors
 */
package org.fcitx.fcitx5.android.input.bar.ui

import android.content.Context
import android.view.View
import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.theme.Theme
import org.fcitx.fcitx5.android.input.candidates.CandidateItemUi
import splitties.dimensions.dp
import splitties.views.dsl.constraintlayout.after
import splitties.views.dsl.constraintlayout.before
import splitties.views.dsl.constraintlayout.centerVertically
import splitties.views.dsl.constraintlayout.constraintLayout
import splitties.views.dsl.constraintlayout.endOfParent
import splitties.views.dsl.constraintlayout.lParams
import splitties.views.dsl.constraintlayout.startOfParent
import splitties.views.dsl.core.Ui
import splitties.views.dsl.core.add
import splitties.views.dsl.core.lParams as linearLParams
import splitties.views.dsl.core.verticalLayout
import splitties.views.dsl.core.matchParent
import splitties.views.dsl.core.wrapContent

class CandidateUi(override val ctx: Context, theme: Theme, private val horizontalView: View) : Ui {

    companion object {
        const val BlackBerryLeftSlot = 0
        const val BlackBerryInnerLeftSlot = 1
        const val BlackBerryCenterSlot = 2
        const val BlackBerryInnerRightSlot = 3
        const val BlackBerryRightSlot = 4
        const val BlackBerryBottomRowKeyCount = 5
    }

    private val candidateRowHeightDp = AppPrefs.getInstance().candidateBar.let { prefs ->
        CandidateItemUi.rowHeightDp(
            prefs.showCandidateComment.getValue(),
            prefs.candidateTextFontSize.getValue(),
        )
    }

    val prevPageButton = ToolButton(ctx, R.drawable.ic_baseline_arrow_prev_24, theme).apply {
        id = R.id.prev_candidate_btn
        visibility = View.INVISIBLE
        image.setPadding(ctx.dp(6), ctx.dp(6), ctx.dp(6), ctx.dp(6))
    }

    val nextPageButton = ToolButton(ctx, R.drawable.ic_baseline_arrow_next_24, theme).apply {
        id = R.id.next_candidate_btn
        visibility = View.INVISIBLE
        image.setPadding(ctx.dp(6), ctx.dp(6), ctx.dp(6), ctx.dp(6))
    }

    val keyboardToggleButton = ToolButton(ctx, R.drawable.ic_baseline_keyboard_24, theme).apply {
        id = R.id.toggle_keyboard_btn
        visibility = View.GONE
        image.setPadding(ctx.dp(6), ctx.dp(6), ctx.dp(6), ctx.dp(6))
    }

    val expandButton = ToolButton(ctx, R.drawable.ic_baseline_expand_more_24, theme).apply {
        id = R.id.expand_candidate_btn
        visibility = View.INVISIBLE
        image.setPadding(ctx.dp(6), ctx.dp(6), ctx.dp(6), ctx.dp(6))
    }

    val chipStrip = ChipStripUi(ctx, theme)

    private val candidateRow = ctx.constraintLayout {
        // 行高在显示注释时是 48dp。按钮若做成同样宽的方块，左右翻页加展开会吃掉近一半宽度，
        // 短词也会被挤成只剩一个。按钮保持行高方便点按，宽度收成 36dp。
        val btnW = dp(36)
        val btnH = dp(candidateRowHeightDp)
        add(prevPageButton, lParams(btnW, btnH) {
            centerVertically()
            startOfParent()
        })
        add(nextPageButton, lParams(btnW, btnH) {
            centerVertically()
            endOfParent()
        })
        add(expandButton, lParams(btnW, btnH) {
            centerVertically()
            before(nextPageButton)
        })
        add(keyboardToggleButton, lParams(btnW, btnH) {
            centerVertically()
            before(expandButton)
        })
        add(horizontalView, lParams {
            centerVertically()
            after(prevPageButton)
            before(keyboardToggleButton)
        })
    }

    override val root = ctx.verticalLayout {
        add(chipStrip.root, linearLParams(matchParent, wrapContent))
        // 显示拼音/翻译时行高随字号走，默认 48dp，注释底边仍完整。
        add(candidateRow, linearLParams(matchParent, dp(candidateRowHeightDp)))
    }
}
