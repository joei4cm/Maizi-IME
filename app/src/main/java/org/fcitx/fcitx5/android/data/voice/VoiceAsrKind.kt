/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import org.fcitx.fcitx5.android.R
import org.fcitx.fcitx5.android.data.prefs.ManagedPreferenceEnum

/**
 * 本地语音识别引擎。模型按需下载，互不影响。
 *
 * - [Streaming]：默认。X-ASR 流式，说话时逐字出预览，停顿后可改写尾巴。中英文可以混着说。
 * - [TinyAsr]：Telegram TinyASR。按所选语言下载对应模型包，约 36 MB。自己做流式预览，不依赖 X-ASR。
 * - [SenseVoice]：体积小、CPU 轻，覆盖中英日韩粤；若已下载，流式上屏后用它再校正一次。
 * - [Qwen3]：Qwen3-ASR-0.6B int8。更准、语种更多，体积大约 940 MB；流式上屏后用它再校正一次。
 */
enum class VoiceAsrKind(
    override val stringRes: Int,
    val approxSizeMb: Int,
) : ManagedPreferenceEnum {
    Streaming(R.string.voice_asr_kind_streaming, 128),
    TinyAsr(R.string.voice_asr_kind_tinyasr, 36),
    SenseVoice(R.string.voice_asr_kind_sensevoice, 230),
    Qwen3(R.string.voice_asr_kind_qwen3, 940),
}
