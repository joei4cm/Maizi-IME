/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * 流式识别的展示文本：已确认的前文加上当前还可能被改写的尾巴。
 * 英文词之间补空格，中文直接相接。
 */
object VoiceStreamText {

    fun join(stable: String, partial: String): String {
        val head = stable.trim()
        val tail = partial.trim()
        if (head.isEmpty()) return tail
        if (tail.isEmpty()) return head
        val left = head.last()
        val right = tail.first()
        val space = left.code < 128 && right.code < 128 &&
            (left.isLetterOrDigit() && right.isLetterOrDigit())
        return if (space) "$head $tail" else head + tail
    }

    /** 端点到达时，把当前尾巴收成已确认前文。 */
    fun commitPartial(stable: String, partial: String): String = join(stable, partial)
}
