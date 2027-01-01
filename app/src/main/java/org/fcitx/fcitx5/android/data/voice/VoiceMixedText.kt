/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * 中英混合识别结果的整理。
 *
 * 流式模型会在中文和英文之间留空格，但端点把一句话切开后，拼接可能把空格丢掉。
 * 校正模型如果锁在单一语言，还可能把另一种文字整段改掉。
 */
object VoiceMixedText {

    fun normalize(text: String): String {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return ""
        val out = StringBuilder(trimmed.length + 4)
        var pendingSpace = false
        for (ch in trimmed) {
            if (ch.isWhitespace()) {
                pendingSpace = out.isNotEmpty()
                continue
            }
            if (out.isNotEmpty()) {
                val prev = out.last()
                if (pendingSpace || needsSpace(prev, ch)) out.append(' ')
            }
            out.append(ch)
            pendingSpace = false
        }
        return out.toString()
    }

    fun join(stable: String, partial: String): String {
        val head = stable.trim()
        val tail = continueAfter(head, partial)
        if (head.isEmpty()) return normalize(tail)
        if (tail.isEmpty()) return normalize(head)
        val gap = if (needsSpace(head.last(), tail.first()) ||
            (head.last().isLatinLetter() && tail.first().isLatinLetter())
        ) {
            " "
        } else {
            ""
        }
        return normalize(head + gap + tail)
    }

    fun hasChinese(text: String): Boolean = text.any { it.isCjk() }

    fun hasEnglish(text: String): Boolean = text.any { it.isLatinLetter() }

    fun isMixed(text: String): Boolean = hasChinese(text) && hasEnglish(text)

    /**
     * 流式预览已经同时认出中文和英文时，校正结果如果丢掉其中一种文字，就保留预览。
     */
    fun prefer(streamed: String, corrected: String): String {
        val live = normalize(streamed)
        val next = normalize(corrected)
        if (next.isEmpty()) return live
        if (live.isEmpty()) return next
        if (isMixed(live) && (!hasChinese(next) || !hasEnglish(next))) return live
        return next
    }

    /**
     * 端点重置后，下一段开头有时会再带一个标点。
     * 前文已经以标点结束时，去掉这段重复的开头，避免「很好。。下一句」。
     */
    fun continueAfter(stable: String, partial: String): String {
        var tail = partial.trim()
        val head = stable.trim()
        if (head.isEmpty() || tail.isEmpty()) return tail
        if (!head.last().isSentencePunct()) return tail
        while (tail.isNotEmpty() && (tail.first().isSentencePunct() || tail.first().isWhitespace())) {
            tail = tail.drop(1).trimStart()
        }
        return tail
    }

    private fun Char.isSentencePunct(): Boolean =
        this in "。．.！？!?，,、；;：:…—～~"

    /** 中英交界补一个空格。标点和数字不拆开。 */
    fun needsSpace(left: Char, right: Char): Boolean {
        val leftLatin = left.isLatinLetter()
        val rightLatin = right.isLatinLetter()
        return (leftLatin && right.isCjk()) || (left.isCjk() && rightLatin)
    }

    private fun Char.isLatinLetter(): Boolean = this in 'A'..'Z' || this in 'a'..'z'

    private fun Char.isCjk(): Boolean = code in 0x4E00..0x9FFF
}
