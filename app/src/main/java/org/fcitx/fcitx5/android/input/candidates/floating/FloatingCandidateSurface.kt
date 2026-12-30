/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.input.candidates.floating

/**
 * 悬浮候选窗只在物理键盘独占输入面时出现。
 *
 * 屏幕键盘或候选栏所在的输入视图一旦露出来，竖排候选就不能再画：
 * 它会盖住聊天内容和按键。虚拟键盘模式同样禁止。事件订阅标志不能单独决定显示，
 * 因为符号面板等路径会在物理模式下把输入视图重新亮出来。
 */
object FloatingCandidateSurface {
    fun allows(virtualKeyboard: Boolean, inputViewVisible: Boolean): Boolean =
        !virtualKeyboard && !inputViewVisible

    fun shouldShow(surfaceActive: Boolean, hasContent: Boolean): Boolean =
        surfaceActive && hasContent

    /**
     * 输入视图还在屏幕上时，任何把悬浮窗设成可见的请求都改成隐藏。
     * 物理键盘独占输入面时原样放行，由调用方决定显示还是收起。
     */
    fun blocksVisible(surfaceActive: Boolean, requestedVisible: Boolean): Boolean =
        !surfaceActive && requestedVisible
}
