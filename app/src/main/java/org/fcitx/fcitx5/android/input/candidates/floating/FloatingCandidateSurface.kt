/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */

package org.fcitx.fcitx5.android.input.candidates.floating

/**
 * 悬浮候选窗只在物理键盘模式里当候选面。
 *
 * 虚拟键盘把候选交给栏上的横向列表。[handleEvents] 为 false 时，触摸纠错和语音联想
 * 仍会把本地候选推进来，翻译芯片也会晚到。这些回调如果把窗口设成可见，就会盖住软键盘。
 */
object FloatingCandidateSurface {
    fun shouldShow(handleEvents: Boolean, hasContent: Boolean): Boolean =
        handleEvents && hasContent

    /**
     * 软键盘模式下，任何把悬浮窗设成可见的请求都改成隐藏。
     * 物理键盘模式原样放行，由调用方决定显示还是收起。
     */
    fun blocksVisible(handleEvents: Boolean, requestedVisible: Boolean): Boolean =
        !handleEvents && requestedVisible
}
