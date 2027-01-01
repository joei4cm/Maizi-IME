/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.voice

import android.os.Bundle
import android.os.Handler
import android.view.KeyEvent
import android.view.inputmethod.CompletionInfo
import android.view.inputmethod.CorrectionInfo
import android.view.inputmethod.ExtractedText
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoicePreviewEditTest {

    @Test
    fun unchangedTextHasNoSpan() {
        assertNull(VoicePreviewEdit.span("今天天气很好", "今天天气很好"))
    }

    @Test
    fun correctionReplacesOnlyTheChangedWord() {
        val span = VoicePreviewEdit.span("我明天去医院", "我明天去公司")!!
        assertEquals(4, span.start)
        assertEquals(6, span.end)
        assertEquals("公司", span.replacement)
    }

    @Test
    fun appendKeepsTheExistingPrefix() {
        val span = VoicePreviewEdit.span("今天", "今天天气")!!
        assertEquals(2, span.start)
        assertEquals(2, span.end)
        assertEquals("天气", span.replacement)
    }

    @Test
    fun shorterCorrectionDeletesTheTail() {
        val span = VoicePreviewEdit.span("我们下午三点", "我们下午")!!
        assertEquals(4, span.start)
        assertEquals(6, span.end)
        assertEquals("", span.replacement)
    }

    @Test
    fun revisionsReplaceThePreviewWhenTheEditorKeepsComposing() {
        val editor = FakeEditor(honorRegion = true)
        play(editor, "前文", listOf("华。", "华为。", "华为制造。", "华为致力于推动。", "请注意脚下安全。"))
        assertEquals("前文请注意脚下安全。后文", editor.text)
    }

    @Test
    fun deletingThePreviewTailIsAUserEdit() {
        assertEquals(true, VoicePreviewEdit.userClearedTail("前文今天天气", 2, "今天天气很好"))
        assertEquals(true, VoicePreviewEdit.userClearedTail("前文", 2, "今天天气很好"))
        assertEquals(false, VoicePreviewEdit.userClearedTail("前文今天天气很好", 2, "今天天气很好"))
        assertEquals(false, VoicePreviewEdit.userClearedTail("前文华。华为。", 2, "华。"))
    }

    @Test
    fun committedPartialsAreRewrittenToTheLatestSentence() {
        // 有的输入框每次 setComposingText 都先把上一句定稿，下一句接在后面。
        val editor = FakeEditor(honorRegion = false, commitEachWrite = true)
        play(editor, "", listOf("华。", "华为。", "华为制造。", "请注意脚下安全。"))
        assertEquals("请注意脚下安全。", editor.text)
    }

    @Test
    fun appendThenCorrectionDoesNotLeaveTheOldSentence() {
        // 有的输入框在 finishComposingText 之后拒绝 setComposingRegion。
        // 追加如果先结束 composing，下一句整句改写只会换掉尾巴，旧句会留在前面。
        val editor = FakeEditor(honorRegion = false)
        play(
            editor,
            "",
            listOf(
                "华。",
                "华为。",
                "华为制造。",
                "华为致力于推动。",
                "东方体育中心到了。",
                "东方体育中心到了。请注意脚下安全。",
                "东方体育中心到了。请注意脚下安全。门灯闪烁时，请勿上下车。",
            ),
        )
        assertEquals("东方体育中心到了。请注意脚下安全。门灯闪烁时，请勿上下车。", editor.text)
    }

    private fun play(editor: FakeEditor, prefix: String, partials: List<String>) {
        editor.text = prefix + "后文".takeIf { prefix.isNotEmpty() }.orEmpty()
        editor.sel = prefix.length
        var preview = ""
        val base = prefix.length
        for (partial in partials) {
            if (preview.isEmpty()) {
                editor.setComposingText(partial, 1)
                VoicePreviewEdit.ensurePreview(editor, base, partial)
            } else {
                VoicePreviewEdit.apply(editor, base, preview, partial)
            }
            preview = partial
        }
    }

    /**
     * 只实现预览改写用到的编辑动作。
     * honorRegion 为 false 时模拟不接受区间 composing 的输入框。
     * commitEachWrite 时每次写入都先结束上一句，新句接在后面。
     */
    private class FakeEditor(
        private val honorRegion: Boolean,
        private val commitEachWrite: Boolean = false,
    ) : InputConnection {
        var text = ""
        var sel = 0
        private var c0 = -1
        private var c1 = -1

        override fun setComposingText(text: CharSequence, newCursorPosition: Int): Boolean {
            val piece = text.toString()
            if (commitEachWrite && c0 >= 0) {
                c0 = -1
                c1 = -1
            }
            if (c0 >= 0) {
                this.text = this.text.substring(0, c0) + piece + this.text.substring(c1)
                c1 = c0 + piece.length
                sel = c1
            } else {
                this.text = this.text.substring(0, sel) + piece + this.text.substring(sel)
                c0 = sel
                c1 = sel + piece.length
                sel = c1
            }
            return true
        }

        override fun finishComposingText(): Boolean {
            c0 = -1
            c1 = -1
            return true
        }

        override fun setComposingRegion(start: Int, end: Int): Boolean {
            if (!honorRegion) return false
            if (start < 0 || end > text.length || start > end) return false
            c0 = start
            c1 = end
            return true
        }

        override fun setSelection(start: Int, end: Int): Boolean {
            sel = start
            return true
        }

        override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
            val from = (sel - beforeLength).coerceAtLeast(0)
            val to = (sel + afterLength).coerceAtMost(text.length)
            text = text.substring(0, from) + text.substring(to)
            if (c0 >= 0) {
                c0 = -1
                c1 = -1
            }
            sel = from
            return true
        }

        override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence =
            text.substring((sel - n).coerceAtLeast(0), sel)

        override fun getTextAfterCursor(n: Int, flags: Int): CharSequence =
            text.substring(sel, (sel + n).coerceAtMost(text.length))

        override fun beginBatchEdit(): Boolean = true
        override fun endBatchEdit(): Boolean = true
        override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean = false
        override fun commitCompletion(text: CompletionInfo?): Boolean = false
        override fun commitCorrection(correctionInfo: CorrectionInfo?): Boolean = false
        override fun deleteSurroundingTextInCodePoints(beforeLength: Int, afterLength: Int): Boolean = false
        override fun getCursorCapsMode(reqModes: Int): Int = 0
        override fun getExtractedText(request: ExtractedTextRequest?, flags: Int): ExtractedText? = null
        override fun getSelectedText(flags: Int): CharSequence? = null
        override fun getHandler(): Handler? = null
        override fun clearMetaKeyStates(states: Int): Boolean = false
        override fun reportFullscreenMode(enabled: Boolean): Boolean = false
        override fun performEditorAction(editorAction: Int): Boolean = false
        override fun performContextMenuAction(id: Int): Boolean = false
        override fun performPrivateCommand(action: String?, data: Bundle?): Boolean = false
        override fun requestCursorUpdates(cursorUpdateMode: Int): Boolean = false
        override fun sendKeyEvent(event: KeyEvent?): Boolean = false
        override fun closeConnection() {}
        override fun commitContent(inputContentInfo: InputContentInfo, flags: Int, opts: Bundle?): Boolean = false
    }
}
