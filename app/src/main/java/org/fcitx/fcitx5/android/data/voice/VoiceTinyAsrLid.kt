/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import java.util.Locale

/**
 * TinyASR 自己不猜语言。自动检测时，识别先按系统语言出字，tinylid 听清后再决定要不要换语言重认。
 * 短窗口经常判错，所以按已听到的语音长度提高把握门槛；说完仍不够稳时继续用系统语言。
 */
object VoiceTinyAsrLid {

    /** 听到这么多毫秒语音（停顿不算）后再判一次。 */
    val STEPS_MS = intArrayOf(1000, 2000, 5000, 10000, 20000)

    /** 说完后至少这么有把握，才采用检出的语言。 */
    const val FINISH_MIN_P = 0.5f

    data class Guess(val code: String, val p: Float)

    fun parse(raw: String): Guess? {
        val tab = raw.indexOf('\t')
        if (tab <= 0 || tab == raw.lastIndex) return null
        val p = raw.substring(tab + 1).toFloatOrNull() ?: return null
        return Guess(raw.substring(0, tab), p)
    }

    /** 这一段语音长度刚跨过的检测点；没有新的点则返回 null。 */
    fun dueStep(speechMs: Int, checkedThroughMs: Int): Int? {
        for (step in STEPS_MS) {
            if (speechMs >= step && checkedThroughMs < step) return step
        }
        return null
    }

    fun minConfidence(speechMs: Int): Float {
        if (speechMs < 1000) return 2f
        if (speechMs < 2000) return 0.85f
        if (speechMs < 5000) return 0.75f
        if (speechMs < 10000) return 0.6f
        return 0.5f
    }

    fun sureEnough(speechMs: Int, p: Float): Boolean = p >= minConfidence(speechMs)

    /**
     * 候选写成识别模型用的代码。读音相同的写法只留系统语言那一种排在最前，
     * tinylid 会返回排在前面的那个。
     */
    fun candidates(locale: Locale = Locale.getDefault()): String {
        val first = VoiceTinyAsrLang.fromLocale(locale).code
        val rest = VoiceTinyAsrLang.entries
            .filter { it != VoiceTinyAsrLang.Auto && it.code != first }
            .map { it.code }
        return (listOf(first) + rest).joinToString(",")
    }

    /** 检出的语言和正在出字的语言不同时，才换会话并把已经说过的声音重认一遍。 */
    fun needsNewSession(current: VoiceTinyAsrLang, detected: VoiceTinyAsrLang): Boolean {
        return current.code != detected.code
    }

    fun languageOf(code: String, locale: Locale = Locale.getDefault()): VoiceTinyAsrLang {
        VoiceTinyAsrLang.entries.firstOrNull { it.code == code }?.let { return it }
        val preferred = VoiceTinyAsrLang.fromLocale(locale)
        if (preferred.code == code || preferred.code.startsWith("$code-") || preferred.code.startsWith("${code}_")) {
            return preferred
        }
        return VoiceTinyAsrLang.entries.firstOrNull {
            it != VoiceTinyAsrLang.Auto &&
                (it.code == code || it.code.startsWith("$code-") || it.code.startsWith("${code}_"))
        } ?: preferred
    }
}
