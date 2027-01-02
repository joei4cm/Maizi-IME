/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

/**
 * 空格键对候选栏做什么。虚拟键盘、物理键盘的横条和悬浮窗共用这一套。
 *
 * 正在组词（预编辑非空）时，中文空格上屏首选。上屏之后候选栏上的是联想词，
 * 预编辑已经空了：这时空格只插入空格并收起联想。否则每按一次空格都会把
 * 联想首选顶上去，下一轮联想马上再出来，看起来像一直在自动联想。
 *
 * 英文单词联想组词时，空格原样交给引擎上屏已打字母。这时清掉引擎状态会丢掉这些字母。
 *
 * 日语默认是先出假名，空格才变换成汉字，回车上屏。组词中的空格必须交给 Anthy。
 */
object SpaceCandidatePick {

    const val JAPANESE_IME = "anthy"

    enum class Action { SelectCandidate, DismissPrediction, PassThrough }

    fun picksFirstCandidate(uniqueName: String, englishCommitsLetters: Boolean): Boolean =
        uniqueName != JAPANESE_IME && !englishCommitsLetters

    fun decide(spaceIsPickKey: Boolean, composing: Boolean): Action = when {
        !composing -> Action.DismissPrediction
        spaceIsPickKey -> Action.SelectCandidate
        else -> Action.PassThrough
    }
}
