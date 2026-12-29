/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * 用光标前的已有文本校正语音识别结果：去掉和前文重复的开头，并剥掉句首口头禅。
 * 不改写已经上屏的前文；前文只作为上下文。
 */
object VoiceContextCorrect {

    private val fillers = listOf("嗯", "啊", "呃", "额", "那个", "就是")

    fun apply(before: String, transcript: String): String {
        var text = transcript.trim()
        if (text.isEmpty()) return ""
        text = stripFillers(text)
        text = stripOverlap(before, text)
        return text.trim()
    }

    /** 前文尾部和识别开头重复时，只保留新说的部分。至少重复 2 个字才剥，避免误伤单字。 */
    fun stripOverlap(before: String, transcript: String): String {
        val prev = before.trimEnd()
        if (prev.isEmpty() || transcript.isEmpty()) return transcript
        val max = minOf(prev.length, transcript.length, 24)
        for (n in max downTo 2) {
            if (prev.regionMatches(prev.length - n, transcript, 0, n, ignoreCase = true)) {
                return transcript.substring(n).trimStart()
            }
        }
        return transcript
    }

    private fun stripFillers(text: String): String {
        var out = text
        var changed = true
        while (changed && out.isNotEmpty()) {
            changed = false
            for (f in fillers) {
                if (out.startsWith(f) && out.length > f.length) {
                    val rest = out.substring(f.length).trimStart('，', ',', ' ', '、')
                    if (rest.isNotEmpty()) {
                        out = rest
                        changed = true
                    }
                }
            }
        }
        return out
    }
}
