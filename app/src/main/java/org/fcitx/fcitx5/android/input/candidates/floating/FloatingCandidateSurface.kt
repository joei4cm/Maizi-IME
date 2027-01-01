/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.input.candidates.floating

/**
 * 候选面始终是底部横向候选栏。竖向悬浮窗不再出现，避免盖住聊天内容，
 * 也避免飞字按列选词时对不上纵向列表。
 */
object FloatingCandidateSurface {
    fun allows(virtualKeyboard: Boolean, inputViewVisible: Boolean): Boolean = false

    fun shouldShow(surfaceActive: Boolean, hasContent: Boolean): Boolean =
        surfaceActive && hasContent

    /**
     * 输入视图还在屏幕上时，任何把悬浮窗设成可见的请求都改成隐藏。
     * 物理键盘独占输入面时原样放行，由调用方决定显示还是收起。
     */
    fun blocksVisible(surfaceActive: Boolean, requestedVisible: Boolean): Boolean =
        !surfaceActive && requestedVisible
}
