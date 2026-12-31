/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * 用体积门槛判断模型文件是否真的下完，避免空文件 / 下到一半被当成 Ready。
 */
object VoiceAsrReady {

    const val SENSE_VOICE_MODEL_MIN_BYTES = 200L * 1024 * 1024
    const val SENSE_VOICE_TOKENS_MIN_BYTES = 1024L
    /** silero_vad.onnx（v4/v5）约 0.2–0.7MB，不要用 1MB 门槛，否则下完也会 too small。 */
    const val VAD_MIN_BYTES = 200L * 1024

    const val QWEN_FRONTEND_MIN_BYTES = 30L * 1024 * 1024
    const val QWEN_ENCODER_MIN_BYTES = 150L * 1024 * 1024
    const val QWEN_DECODER_MIN_BYTES = 600L * 1024 * 1024
    const val QWEN_VOCAB_MIN_BYTES = 1024L * 1024
    const val QWEN_MERGES_MIN_BYTES = 512L * 1024
    const val QWEN_TOKENIZER_CONFIG_MIN_BYTES = 1024L

    /** 最小的语言包解压后约 33 MB，下载包约 29 MB。门槛低于这个，避免把下完的小包判成没下完。 */
    const val TINYASR_MODEL_MIN_BYTES = 32L * 1024 * 1024
    const val TINYASR_GZ_MIN_BYTES = 25L * 1024 * 1024
    /** TinyASR 自带的 silero_vad 约 2.1 MB；sherpa 那份权重对不上，不能共用。 */
    const val TINYASR_VAD_MIN_BYTES = 1500L * 1024
    const val TINYASR_VAD_GZ_MIN_BYTES = 400L * 1024
    /** tinylid.bin 解压后约 4.4 MB，压缩包约 3.9 MB。 */
    const val TINYASR_LID_MIN_BYTES = 4L * 1024 * 1024
    const val TINYASR_LID_GZ_MIN_BYTES = 3L * 1024 * 1024

    const val STREAM_ENCODER_MIN_BYTES = 80L * 1024 * 1024
    const val STREAM_DECODER_MIN_BYTES = 4L * 1024 * 1024
    const val STREAM_JOINER_MIN_BYTES = 1L * 1024 * 1024
    const val STREAM_TOKENS_MIN_BYTES = 1024L

    fun tinyAsr(
        modelBytes: Long,
        tinyVadBytes: Long,
        sherpaVadBytes: Long,
        lidBytes: Long = TINYASR_LID_MIN_BYTES,
        requireLid: Boolean = false,
    ): Boolean {
        return modelBytes >= TINYASR_MODEL_MIN_BYTES &&
            tinyVadBytes >= TINYASR_VAD_MIN_BYTES &&
            sherpaVadBytes >= VAD_MIN_BYTES &&
            (!requireLid || lidBytes >= TINYASR_LID_MIN_BYTES)
    }

    fun streaming(
        encoderBytes: Long,
        decoderBytes: Long,
        joinerBytes: Long,
        tokensBytes: Long,
        vadBytes: Long,
    ): Boolean {
        return encoderBytes >= STREAM_ENCODER_MIN_BYTES &&
            decoderBytes >= STREAM_DECODER_MIN_BYTES &&
            joinerBytes >= STREAM_JOINER_MIN_BYTES &&
            tokensBytes >= STREAM_TOKENS_MIN_BYTES &&
            vadBytes >= VAD_MIN_BYTES
    }

    fun senseVoice(modelBytes: Long, tokensBytes: Long, vadBytes: Long): Boolean {
        return modelBytes >= SENSE_VOICE_MODEL_MIN_BYTES &&
            tokensBytes >= SENSE_VOICE_TOKENS_MIN_BYTES &&
            vadBytes >= VAD_MIN_BYTES
    }

    fun qwen3(
        frontendBytes: Long,
        encoderBytes: Long,
        decoderBytes: Long,
        vocabBytes: Long,
        mergesBytes: Long,
        tokenizerConfigBytes: Long,
        vadBytes: Long,
    ): Boolean {
        return frontendBytes >= QWEN_FRONTEND_MIN_BYTES &&
            encoderBytes >= QWEN_ENCODER_MIN_BYTES &&
            decoderBytes >= QWEN_DECODER_MIN_BYTES &&
            vocabBytes >= QWEN_VOCAB_MIN_BYTES &&
            mergesBytes >= QWEN_MERGES_MIN_BYTES &&
            tokenizerConfigBytes >= QWEN_TOKENIZER_CONFIG_MIN_BYTES &&
            vadBytes >= VAD_MIN_BYTES
    }
}
