/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import com.k2fsa.sherpa.onnx.EndpointConfig
import com.k2fsa.sherpa.onnx.EndpointRule
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OnlineModelConfig
import com.k2fsa.sherpa.onnx.OnlineRecognizer
import com.k2fsa.sherpa.onnx.OnlineRecognizerConfig
import com.k2fsa.sherpa.onnx.OnlineStream
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig
import timber.log.Timber

/**
 * 流式识别（X-ASR zipformer）。音频一块块喂进去，[accept] 立刻返回当前假设，
 * 后面的音频可以改写尚未确认的尾巴。端点到达后调用方把尾巴收成前文并 [reset]。
 */
object VoiceStreamingRecognizer {

    private const val SAMPLE_RATE = 16000

    /**
     * X-ASR 流式模型是 zipformer2。写成 zipformer 时，sherpa-onnx 会按旧结构读
     * encoder 元数据，找不到 attention_dims 就直接退出进程。
     */
    internal const val MODEL_TYPE = "zipformer2"

    private var recognizer: OnlineRecognizer? = null
    private var stream: OnlineStream? = null

    @Synchronized
    fun load(): Boolean {
        if (recognizer != null) return true
        if (!VoiceModelManager.isStreamingReady()) return false
        return try {
            recognizer = OnlineRecognizer(config = config())
            true
        } catch (e: Throwable) {
            Timber.e(e, "failed to load streaming voice model")
            release()
            false
        }
    }

    @Synchronized
    fun begin(): Boolean {
        if (!load()) return false
        stream?.release()
        stream = recognizer!!.createStream()
        return true
    }

    /**
     * 喂入一块 16kHz PCM，返回当前未确认文本。未开始会话时返回空串。
     * 端点由 [atEndpoint] 另行查询。
     */
    @Synchronized
    fun accept(samples: FloatArray): String {
        val rec = recognizer ?: return ""
        val st = stream ?: return ""
        if (samples.isEmpty()) return textOf(rec, st)
        return try {
            st.acceptWaveform(samples, SAMPLE_RATE)
            while (rec.isReady(st)) rec.decode(st)
            textOf(rec, st)
        } catch (e: Throwable) {
            Timber.e(e, "streaming voice decode failed")
            if (e is OutOfMemoryError) release()
            ""
        }
    }

    @Synchronized
    fun atEndpoint(): Boolean {
        val rec = recognizer ?: return false
        val st = stream ?: return false
        return rec.isEndpoint(st)
    }

    /** 会话结束：冲掉尾巴并返回最终文本。 */
    @Synchronized
    fun finish(): String {
        val rec = recognizer ?: return ""
        val st = stream ?: return ""
        return try {
            st.inputFinished()
            while (rec.isReady(st)) rec.decode(st)
            textOf(rec, st)
        } catch (e: Throwable) {
            Timber.e(e, "streaming voice finish failed")
            ""
        } finally {
            st.release()
            stream = null
        }
    }

    @Synchronized
    fun reset() {
        val rec = recognizer ?: return
        val st = stream ?: return
        rec.reset(st)
    }

    @Synchronized
    fun release() {
        stream?.release()
        stream = null
        recognizer?.release()
        recognizer = null
    }

    private fun textOf(rec: OnlineRecognizer, st: OnlineStream): String {
        return VoiceMixedText.normalize(rec.getResult(st).text)
    }

    private fun config(): OnlineRecognizerConfig {
        val threads = Runtime.getRuntime().availableProcessors().coerceIn(1, 2)
        return OnlineRecognizerConfig(
            featConfig = FeatureConfig(sampleRate = SAMPLE_RATE),
            modelConfig = OnlineModelConfig(
                transducer = OnlineTransducerModelConfig(
                    encoder = VoiceModelManager.streamEncoderFile.absolutePath,
                    decoder = VoiceModelManager.streamDecoderFile.absolutePath,
                    joiner = VoiceModelManager.streamJoinerFile.absolutePath,
                ),
                tokens = VoiceModelManager.streamTokensFile.absolutePath,
                numThreads = threads,
                modelType = MODEL_TYPE,
                modelingUnit = "cjkchar",
            ),
            endpointConfig = EndpointConfig(
                rule1 = EndpointRule(false, 2.4f, 0f),
                rule2 = EndpointRule(true, 1.2f, 0f),
                rule3 = EndpointRule(false, 0f, 20f),
            ),
            enableEndpoint = true,
            decodingMethod = "greedy_search",
        )
    }
}
