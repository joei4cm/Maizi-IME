/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * 流式识别的展示文本：已确认的前文加上当前还可能被改写的尾巴。
 * 英文词之间、中文和英文之间都补空格，中文直接相接。
 */
object VoiceStreamText {

    fun join(stable: String, partial: String): String = VoiceMixedText.join(stable, partial)

    /** 端点到达时，把当前尾巴收成已确认前文。 */
    fun commitPartial(stable: String, partial: String): String = join(stable, partial)
}
