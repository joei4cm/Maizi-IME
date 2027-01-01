/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.voice

import android.view.inputmethod.InputConnection

/**
 * 听写预览的改法。整段预览留在 composing 里，每次换成最新的一句。
 * 追加时不要先结束 composing：有的输入框随后不接受 setComposingRegion，
 * 下一句只会换掉尾巴，前面已经定稿的字会留下来。
 */
object VoicePreviewEdit {

    data class Span(val start: Int, val end: Int, val replacement: String)

    /** 新旧文本不同的那一段。[start] / [end] 是旧文本里的下标，不拆开代理对。 */
    fun span(old: String, new: String): Span? {
        if (old == new) return null
        var prefix = 0
        val limit = minOf(old.length, new.length)
        while (prefix < limit && old[prefix] == new[prefix]) prefix++
        prefix = backUpSurrogate(old, new, prefix)
        var oldEnd = old.length
        var newEnd = new.length
        while (oldEnd > prefix && newEnd > prefix && old[oldEnd - 1] == new[newEnd - 1]) {
            oldEnd--
            newEnd--
        }
        if (oldEnd < old.length && old[oldEnd].isLowSurrogate()) {
            oldEnd++
            newEnd++
        }
        return Span(prefix, oldEnd, new.substring(prefix, newEnd))
    }

    fun apply(ic: InputConnection, base: Int, old: String, new: String) {
        if (old == new) return
        ic.beginBatchEdit()
        try {
            // 整段预览一直留在 composing 里，下一次直接换成新句。
            // 追加时如果先 finishComposingText，有的输入框不再接受 setComposingRegion，
            // 后一次整句写入只会换掉尾巴，前面已经定稿的字会留下来，看起来像说了两遍。
            if (base >= 0) ic.setComposingRegion(base, base + old.length)
            ic.setComposingText(new, 1)
            if (previewEquals(ic, base, new) == false) {
                rewritePreview(ic, base, new)
            }
        } finally {
            ic.endBatchEdit()
        }
    }

    /** 读得到输入框时，确认光标前的预览已经是 [expected]。读不到就返回 null，不据此重写。 */
    private fun previewEquals(ic: InputConnection, base: Int, expected: String): Boolean? {
        val before = ic.getTextBeforeCursor(MAX_FIELD, 0)?.toString() ?: return null
        if (base < 0 || before.length != base + expected.length) return false
        return before.regionMatches(base, expected, 0, expected.length)
    }

    /**
     * 输入框把新句插在旧预览后面，或只换掉了 composing 里的尾巴时，
     * 删掉从预览起点到光标的那段，再写入完整新句。
     */
    private fun rewritePreview(ic: InputConnection, base: Int, new: String) {
        val before = ic.getTextBeforeCursor(MAX_FIELD, 0)?.toString() ?: run {
            ic.setComposingText(new, 1)
            return
        }
        if (base < 0 || base > before.length) {
            ic.setComposingText(new, 1)
            return
        }
        // 光标在预览末尾。从预览起点删到光标，原文后缀留在光标后面。
        val stale = before.length - base
        ic.finishComposingText()
        ic.setSelection(before.length, before.length)
        if (stale > 0) ic.deleteSurroundingText(stale, 0)
        ic.setComposingText(new, 1)
    }

    private const val MAX_FIELD = 10000

    private fun backUpSurrogate(old: String, new: String, prefix: Int): Int {
        var at = prefix
        if (at > 0 && at < old.length && old[at - 1].isHighSurrogate()) at--
        if (at > 0 && at < new.length && new[at - 1].isHighSurrogate()) at--
        return at
    }
}
