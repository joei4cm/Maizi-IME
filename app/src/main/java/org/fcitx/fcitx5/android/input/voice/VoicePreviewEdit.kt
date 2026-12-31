/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.voice

import android.view.inputmethod.InputConnection

/**
 * 听写预览的改法。后面的识别改了前面的词时，只替换改动的那一段，
 * 不把整句重新 setComposingText。有的输入框会把整句替换画成先再写入一遍、再删掉旧句。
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
        val change = span(old, new) ?: return
        val kept = change.start > 0 || change.end < old.length
        if (!kept || base < 0) {
            ic.setComposingText(new, 1)
            return
        }
        ic.beginBatchEdit()
        try {
            val from = base + change.start
            val to = base + change.end
            // 空区间在有的输入框里不算 composing。先把光标放到插入点，再写入新增的字。
            val narrowed = if (from == to) {
                ic.finishComposingText() && ic.setSelection(from, from)
            } else {
                ic.setComposingRegion(from, to)
            }
            if (!narrowed) {
                ic.setComposingText(new, 1)
                return
            }
            ic.setComposingText(change.replacement, 1)
            if (previewEquals(ic, base, new) == false) {
                rewritePreview(ic, base, old, change.replacement, new)
            }
            ic.setComposingRegion(base, base + new.length)
            ic.setSelection(base + new.length, base + new.length)
        } finally {
            ic.endBatchEdit()
        }
    }

    /** 读得到输入框时，确认预览已经是 [expected]。读不到就返回 null，不据此重写。 */
    private fun previewEquals(ic: InputConnection, base: Int, expected: String): Boolean? {
        val text = fieldText(ic, base, expected.length) ?: return null
        if (base + expected.length > text.length) return false
        return text.regionMatches(base, expected, 0, expected.length)
    }

    /**
     * 输入框没按区间替换时，预览位置上可能只剩替换词，或还是旧句。
     * 按实际留下的那段换回完整新句。
     */
    private fun rewritePreview(
        ic: InputConnection,
        base: Int,
        old: String,
        replacement: String,
        new: String,
    ) {
        val text = fieldText(ic, base, maxOf(old.length, new.length, replacement.length)) ?: run {
            ic.setComposingText(new, 1)
            return
        }
        if (base > text.length) {
            ic.setComposingText(new, 1)
            return
        }
        val rest = text.substring(base)
        if (rest.startsWith(new)) return
        val currentLen = when {
            replacement.isNotEmpty() && rest.startsWith(replacement) -> replacement.length
            rest.startsWith(old) -> old.length
            else -> {
                ic.setComposingText(new, 1)
                return
            }
        }
        if (!ic.setComposingRegion(base, base + currentLen)) {
            ic.setComposingText(new, 1)
            return
        }
        ic.setComposingText(new, 1)
    }

    private fun fieldText(ic: InputConnection, base: Int, previewLen: Int): String? {
        val want = base + previewLen + 8
        val before = ic.getTextBeforeCursor(want, 0)?.toString() ?: return null
        val after = ic.getTextAfterCursor(want, 0)?.toString() ?: return null
        return before + after
    }

    private fun backUpSurrogate(old: String, new: String, prefix: Int): Int {
        var at = prefix
        if (at > 0 && at < old.length && old[at - 1].isHighSurrogate()) at--
        if (at > 0 && at < new.length && new[at - 1].isHighSurrogate()) at--
        return at
    }
}
