/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.voice

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import com.k2fsa.sherpa.onnx.SileroVadModelConfig
import com.k2fsa.sherpa.onnx.Vad
import com.k2fsa.sherpa.onnx.VadModelConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import org.fcitx.fcitx5.android.data.prefs.AppPrefs
import org.fcitx.fcitx5.android.data.voice.VoiceAsrKind
import org.fcitx.fcitx5.android.data.voice.VoiceContextCorrect
import org.fcitx.fcitx5.android.data.voice.VoiceLanguage
import org.fcitx.fcitx5.android.data.voice.VoiceMixedText
import org.fcitx.fcitx5.android.data.voice.VoiceModelManager
import org.fcitx.fcitx5.android.data.voice.VoiceRecognizer
import org.fcitx.fcitx5.android.data.voice.VoiceStreamText
import org.fcitx.fcitx5.android.data.voice.VoiceStreamingRecognizer
import org.fcitx.fcitx5.android.data.voice.VoiceTinyAsrRecognizer
import timber.log.Timber
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * 本地语音输入会话控制：
 * 录音（16kHz 单声道 PCM）→ silero-vad 静音断句 → 当前选中的离线 ASR 整段识别。
 *
 * **流式打字机**：音频边录边送进流式识别，预览跟着说话往前走；后面的音频可以改写还没说完的尾巴。
 * 若另外下载了 SenseVoice / Qwen，结束时再用它整段校正一次。
 * 会话结束（手动停止 / 静音自动结束）才通过 [onSessionEnd] 交最终文本一次性上屏，空串表示放弃。
 * 上屏前用 [contextBefore] 去掉和前文重复的开头。
 *
 * [onAudioLevel] 每 0.1s 发一次当前音量（0..1），驱动录音动画。
 * 所有回调均在主线程发出。
 *
 * Titan Elite 等机：MIC 优先 + 弱音增益；VAD 切不出段时，收尾对整段 PCM 做一次兜底识别
 * （短说完就停、句中无停顿时，单靠 VAD flush 容易空结果）。
 */
class VoiceInputController(
    context: Context,
    private val onPartialText: (String) -> Unit,
    private val onSessionEnd: (String) -> Unit,
    private val onStateChanged: (State) -> Unit,
    private val onAudioLevel: (Float) -> Unit,
    private val onError: (String) -> Unit,
    /** 本会话首次检测到非静音采样时回调一次（物理键盘看不到工具栏音浪时的进声确认）。 */
    private val onMicReceiving: () -> Unit = {},
    /** 开录时光标前的已有文本，供识别结果去重。 */
    private val contextBefore: () -> String = { "" },
) {
    enum class State {
        Idle, Recording, Recognizing
    }

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // 识别按提交顺序串行执行，保证多段语音的累积次序
    private val recognizeDispatcher = Dispatchers.Default.limitedParallelism(1)

    var state: State = State.Idle
        private set

    @Volatile
    private var recording = false

    /** 本会话累积识别文本（只在 recognizeDispatcher / stop 收尾时写读）。 */
    @Volatile
    private var sessionText = ""

    /**
     * 会话代际：start/destroy 递增。stop 的收尾协程在上屏/改状态前核对自己那代，
     * 防止「切字段后旧会话的识别结果迟到上屏/把状态打回 Idle」的竞态（文字串输入框）。
     */
    @Volatile
    private var sessionId = 0

    /** destroy 置位：空结果不要弹「未检测到声音」。 */
    @Volatile
    private var sessionAborted = false

    /** 用户改过预览。收尾时不要把这一轮识别原文交出去。 */
    @Volatile
    private var abandonCommit = false

    /** 本会话读到的峰值幅度（float PCM abs）。 */
    @Volatile
    private var sessionPeakAbs = 0f

    /** 本会话是否有过识别失败（模型加载 / OOM / decode）。 */
    @Volatile
    private var recognizeFailed = false

    /** 本会话是否已发过「麦克风已接收」提示。 */
    @Volatile
    private var micReceivingNotified = false

    // 录音循环复用的转换缓冲与前文缓冲：每 0.1s 的音频不再各 new 一个数组（低端机 GC 抖动）
    private val chunkFloats = FloatArray(SAMPLE_RATE / 10)
    private val prerollBuf = FloatArray(PRE_ROLL_SAMPLES)
    private var prerollLen = 0

    /**
     * 整段会话 PCM（增益后），VAD 空切时兜底整段识别。
     * 最长 [MAX_SESSION_PCM_SAMPLES]（约 30s），再长只丢尾部到点就停攒。
     */
    private val sessionPcm = FloatArray(MAX_SESSION_PCM_SAMPLES)
    private var sessionPcmLen = 0
    private val pcmLock = Any()

    /** 开录时截取的前文。 */
    private var sessionContext = ""

    /** SenseVoice 流式重识别：距上次送去识别的 PCM 长度。 */
    private var lastStreamPcmLen = 0

    @Volatile
    private var streamInFlight = false

    /** 本会话是否走流式识别。 */
    private var liveStreaming = false

    /** 本会话预览走 TinyASR，而不是 X-ASR。 */
    private var liveTinyAsr = false

    /** 识别器还没起来时先收下的音频。起来之后按原顺序送去识别。 */
    private val earlyChunks = ArrayDeque<FloatArray>()
    private val earlyLock = Any()
    @Volatile
    private var recognizerReady = false

    /** 端点已经确认的前文。 */
    private var streamStable = ""

    private val streamQueue = ArrayDeque<FloatArray>()

    /** 会话结束 60s 无新会话就释放识别器（约 300MB 内存），避免常驻拖累整机流畅度。 */
    private val releaseRecognizerRunnable = Runnable {
        scope.launch {
            VoiceRecognizer.release()
            VoiceStreamingRecognizer.release()
            VoiceTinyAsrRecognizer.release()
        }
    }

    private var recorder: AudioRecord? = null
    private var audioSourceIndex = 0
    private var vad: Vad? = null
    private var captureJob: Job? = null
    private val pendingRecognitions = mutableListOf<Job>()

    /**
     * 后台预加载识别模型（1~3 秒），避免第一次识别卡顿。模型未下载时为空操作。
     */
    fun preload() {
        if (!VoiceModelManager.isPreviewReady()) return
        scope.launch {
            if (VoiceModelManager.previewKind() == VoiceAsrKind.TinyAsr) {
                VoiceTinyAsrRecognizer.load()
            } else {
                VoiceStreamingRecognizer.load()
            }
        }
    }

    /**
     * 开始录音会话。需要调用方保证已授予 RECORD_AUDIO 权限、模型已下载。
     */
    @Synchronized
    fun start() {
        if (state != State.Idle) return
        if (!VoiceModelManager.isPreviewReady()) {
            onError("voice model not ready")
            return
        }
        recording = true
        sessionText = ""
        sessionAborted = false
        abandonCommit = false
        sessionPeakAbs = 0f
        recognizeFailed = false
        micReceivingNotified = false
        sessionPcmLen = 0
        lastStreamPcmLen = 0
        streamInFlight = false
        streamStable = ""
        synchronized(streamQueue) { streamQueue.clear() }
        synchronized(earlyLock) {
            earlyChunks.clear()
            recognizerReady = false
        }
        liveStreaming = false
        liveTinyAsr = false
        sessionContext = runCatching { contextBefore() }.getOrDefault("")
        sessionId += 1
        val mySession = sessionId
        prerollLen = 0
        mainHandler.removeCallbacks(releaseRecognizerRunnable)
        // 先切到聆听，麦克风和模型放到后台再开。否则点下去要等初始化结束，提示和动效都会晚一拍。
        setState(State.Recording)
        captureJob = scope.launch(Dispatchers.IO) {
            val opened = try {
                openRecorderFrom(0)
            } catch (e: Exception) {
                Timber.e(e, "failed to create AudioRecord")
                failStart(mySession, e.message ?: "AudioRecord init failed")
                return@launch
            }
            if (opened == null) {
                failStart(mySession, "AudioRecord not initialized")
                return@launch
            }
            val (rec, sourceIdx) = opened
            val localVad = try {
                Vad(
                    config = VadModelConfig(
                        sileroVadModelConfig = SileroVadModelConfig(
                            model = VoiceModelManager.vadFile.absolutePath,
                            // Elite 内置麦偏弱，0.5 经常「有电平但切不出段」
                            threshold = 0.35f,
                            minSilenceDuration = 0.4f,
                            minSpeechDuration = 0.15f,
                            windowSize = 512,
                            maxSpeechDuration = 30f,
                        ),
                        sampleRate = SAMPLE_RATE,
                        numThreads = 1,
                    )
                )
            } catch (e: Exception) {
                Timber.e(e, "failed to create Vad")
                releaseRecorder(rec)
                failStart(mySession, e.message ?: "VAD init failed")
                return@launch
            }
            if (mySession != sessionId || !recording) {
                releaseRecorder(rec)
                localVad.release()
                return@launch
            }
            recorder = rec
            audioSourceIndex = sourceIdx
            vad = localVad
            val beginJob = async {
                liveTinyAsr = VoiceModelManager.previewKind() == VoiceAsrKind.TinyAsr
                val ok = if (liveTinyAsr) {
                    VoiceTinyAsrRecognizer.begin()
                } else {
                    VoiceStreamingRecognizer.begin()
                }
                if (ok && mySession == sessionId) {
                    liveStreaming = true
                    markRecognizerReady()
                } else if (!ok && mySession == sessionId && recording) {
                    Timber.w("streaming recognizer failed to start tiny=%s", liveTinyAsr)
                    // 模型没起来就不要继续录：否则界面停在聆听，说完也没有字。
                    mainHandler.post {
                        onError(ERR_RECOGNIZE)
                        stop()
                    }
                }
                ok
            }
            captureLoop(rec, sourceIdx, localVad)
            beginJob.await()
        }
    }

    private fun failStart(mySession: Int, message: String) {
        if (mySession != sessionId) return
        recording = false
        mainHandler.post {
            if (mySession != sessionId) return@post
            onError(message)
            if (state == State.Recording) setState(State.Idle)
        }
    }

    private fun markRecognizerReady() {
        val pending = synchronized(earlyLock) {
            recognizerReady = true
            val copy = earlyChunks.toList()
            earlyChunks.clear()
            copy
        }
        pending.forEach { enqueueStreamChunk(it) }
    }

    private fun offerStreamChunk(chunk: FloatArray) {
        val ready = synchronized(earlyLock) {
            if (!recognizerReady) {
                earlyChunks.addLast(chunk)
                false
            } else {
                true
            }
        }
        if (ready) enqueueStreamChunk(chunk)
    }

    /**
     * 停止录音并识别剩余语音；全部识别完后 [onSessionEnd] 发最终文本，回到 [State.Idle]。
     */
    @Synchronized
    fun stop() {
        if (state != State.Recording) return
        recording = false
        val mySession = sessionId
        setState(State.Recognizing)
        scope.launch(Dispatchers.IO) {
            try {
                captureJob?.join()
            } catch (_: Exception) {
            }
            val localVad = vad
            if (localVad != null) {
                try {
                    localVad.flush()
                    drainVad(localVad)
                } catch (e: Exception) {
                    Timber.e(e, "VAD flush failed")
                }
                localVad.release()
            }
            vad = null
            recorder?.let { releaseRecorder(it) }
            recorder = null
            // 流式 worker 可能在 join 期间又排出下一块，收尾前等到队列和任务都空。
            while (true) {
                val pending = synchronized(pendingRecognitions) { pendingRecognitions.toList() }
                pending.forEach { it.join() }
                synchronized(pendingRecognitions) { pendingRecognitions.removeAll(pending.toSet()) }
                val busy = streamInFlight || synchronized(streamQueue) { streamQueue.isNotEmpty() }
                if (!busy) break
            }
            val asrKind = AppPrefs.getInstance().voice.voiceAsrKind.getValue()
            if (liveStreaming) {
                val streamed = if (liveTinyAsr) {
                    VoiceTinyAsrRecognizer.finish()
                } else {
                    val tail = VoiceStreamingRecognizer.finish()
                    VoiceStreamText.join(streamStable, tail)
                }
                if (streamed.isNotEmpty()) {
                    sessionText = VoiceContextCorrect.apply(sessionContext, streamed)
                    val preview = sessionText
                    mainHandler.post { onPartialText(preview) }
                }
                liveStreaming = false
                liveTinyAsr = false
            }
            // 选了 SenseVoice / Qwen 且模型已在，结束时整段再识别一次，用更完整的上下文改错。
            // TinyASR 自己收尾，不再走 sherpa 二次校正。
            val needSessionRecognize = sessionPcmLen >= MIN_FORCE_RECOGNIZE_SAMPLES &&
                asrKind != VoiceAsrKind.Streaming &&
                asrKind != VoiceAsrKind.TinyAsr &&
                VoiceModelManager.isReady(asrKind)
            if (needSessionRecognize) {
                Timber.i(
                    "session-recognize kind=%s pcm len=%d peak=%.4f",
                    asrKind, sessionPcmLen, sessionPeakAbs,
                )
                val samples = snapshotPcm()
                // 预览里已经中英混排时，校正也按自动语种识别，避免锁成中文或英文后丢掉另一种文字。
                val language = if (VoiceMixedText.isMixed(sessionText)) {
                    VoiceLanguage.Auto.code
                } else {
                    null
                }
                val text = VoiceRecognizer.recognize(samples, language)
                when {
                    text == null -> recognizeFailed = true
                    text.isNotEmpty() -> {
                        val corrected = VoiceContextCorrect.apply(sessionContext, text)
                        sessionText = VoiceMixedText.prefer(sessionText, corrected)
                        val preview = sessionText
                        mainHandler.post { onPartialText(preview) }
                    }
                }
            } else if (sessionText.isNotEmpty()) {
                sessionText = VoiceContextCorrect.apply(sessionContext, sessionText)
            }
            val abandoned = abandonCommit
            val text = if (abandoned) "" else sessionText
            val peak = sessionPeakAbs
            val failed = recognizeFailed
            val aborted = sessionAborted || abandoned
            val heard = micReceivingNotified
            sessionText = ""
            sessionPcmLen = 0
            if (mySession == sessionId) {
                mainHandler.post {
                    if (text.isEmpty() && !aborted) {
                        onError(
                            when {
                                // 已经提示过「麦克风已接收」就不要再谎称没声音
                                !heard && VoiceCaptureSupport.isNearSilence(peak) -> ERR_NO_AUDIO
                                failed -> ERR_RECOGNIZE
                                else -> ERR_NO_SPEECH
                            }
                        )
                    }
                    onSessionEnd(text)
                }
                setState(State.Idle)
                // 空闲释放：60s 内没有新会话就把 ~300MB 的识别器放掉
                mainHandler.removeCallbacks(releaseRecognizerRunnable)
                mainHandler.postDelayed(releaseRecognizerRunnable, RECOGNIZER_IDLE_RELEASE_MS)
            }
            // 过期会话（已被 destroy 顶替）：什么都别做，避免迟到上屏/状态回退
        }
    }

    /**
     * 用户已经改过预览：停掉这一轮，但不要把识别原文再送上屏。
     * 输入框里留下的字由调用方保留。
     */
    @Synchronized
    fun abandon() {
        abandonCommit = true
        if (state == State.Recording) stop()
    }

    /**
     * 立即终止会话（密码框、输入服务销毁等场景）：丢弃未识别内容，
     * [onSessionEnd] 发空串让调用方清掉 composing 区。
     */
    @Synchronized
    fun destroy() {
        recording = false
        sessionAborted = true
        sessionId += 1 // 顶掉在途的 stop 收尾协程
        captureJob?.cancel()
        captureJob = null
        vad?.let {
            runCatching { it.release() }
        }
        vad = null
        recorder?.let { releaseRecorder(it) }
        recorder = null
        synchronized(pendingRecognitions) { pendingRecognitions.forEach { it.cancel() } }
        synchronized(pendingRecognitions) { pendingRecognitions.clear() }
        prerollLen = 0
        sessionPcmLen = 0
        sessionText = ""
        // 识别器释放放到后台：若此刻有识别任务正持有它的锁，主线程等锁会卡顿
        mainHandler.removeCallbacks(releaseRecognizerRunnable)
        scope.launch {
            VoiceRecognizer.release()
            VoiceStreamingRecognizer.release()
            VoiceTinyAsrRecognizer.release()
        }
        mainHandler.post { onSessionEnd("") }
        setState(State.Idle)
    }

    private fun captureLoop(initialRec: AudioRecord, initialSourceIdx: Int, localVad: Vad) {
        val buf = ShortArray(SAMPLE_RATE / 10) // 0.1s
        val voiceAutoStop = AppPrefs.getInstance().voice.voiceAutoStop
        val voiceAutoStopSeconds = AppPrefs.getInstance().voice.voiceAutoStopSeconds
        var elapsedMs = 0L
        // 距上次语音活动的时刻；0 = 尚未说话（没说话也在计时：开了自动结束就别让会话挂死）
        var lastVoiceMs = 0L
        var currentRec = initialRec
        var sourceIdx = initialSourceIdx
        var triedSilenceFallback = false
        var peakAbs = 0f
        try {
            while (recording) {
                val n = currentRec.read(buf, 0, buf.size)
                if (n <= 0) {
                    Timber.w("AudioRecord.read returned $n source=%d", AUDIO_SOURCES[sourceIdx])
                    // 读失败时立刻换源，别整段会话白录
                    val swapped = swapRecorderIfPossible(currentRec, sourceIdx + 1)
                    if (swapped != null) {
                        currentRec = swapped.first
                        sourceIdx = swapped.second
                        continue
                    }
                    break
                }
                elapsedMs += n * 1000L / SAMPLE_RATE
                // 兜底：单次会话最长 2 分钟，防止录音永不停止
                if (elapsedMs >= MAX_SESSION_MS) {
                    mainHandler.post { stop() }
                    break
                }
                // 就地转换到复用缓冲（不分配）
                for (i in 0 until n) chunkFloats[i] = buf[i] / 32768f
                for (i in 0 until n) {
                    val a = abs(chunkFloats[i])
                    if (a > peakAbs) peakAbs = a
                }
                sessionPeakAbs = peakAbs
                // 弱麦增益：电平能触发「已接收」但 VAD/ASR 仍嫌小 → 抬到目标峰值再喂
                val gain = VoiceCaptureSupport.softGain(peakAbs)
                if (gain > 1f) {
                    for (i in 0 until n) {
                        chunkFloats[i] = (chunkFloats[i] * gain).coerceIn(-1f, 1f)
                    }
                }
                if (!micReceivingNotified && !VoiceCaptureSupport.isNearSilence(peakAbs)) {
                    micReceivingNotified = true
                    mainHandler.post { onMicReceiving() }
                }
                // 音量动画：RMS 映射到 0..1（用增益后，波形跟「模型听到的」一致）
                var sum = 0f
                for (i in 0 until n) sum += chunkFloats[i] * chunkFloats[i]
                val rms = sqrt(sum / n)
                mainHandler.post { onAudioLevel((rms * 4f).coerceIn(0f, 1f)) }
                // Elite 等机：VOICE_RECOGNITION 初始化成功但只吐近零；约 1s 后热切下一源
                if (!triedSilenceFallback &&
                    elapsedMs >= SILENCE_FALLBACK_MS &&
                    VoiceCaptureSupport.isNearSilence(peakAbs)
                ) {
                    triedSilenceFallback = true
                    val swapped = swapRecorderIfPossible(currentRec, sourceIdx + 1)
                    if (swapped != null) {
                        Timber.w(
                            "AudioRecord near-silence on source=%d after %dms, switch to %d",
                            AUDIO_SOURCES[sourceIdx],
                            elapsedMs,
                            AUDIO_SOURCES[swapped.second],
                        )
                        currentRec = swapped.first
                        sourceIdx = swapped.second
                        peakAbs = 0f
                        sessionPeakAbs = 0f
                        sessionPcmLen = 0
                        continue
                    }
                }
                appendSessionPcm(chunkFloats, n)
                appendPreroll(chunkFloats, n)
                if (liveStreaming || !recognizerReady) offerStreamChunk(chunkFloats.copyOf(n))
                else maybeStreamPartial()
                localVad.acceptWaveform(
                    if (n == chunkFloats.size) chunkFloats else chunkFloats.copyOf(n)
                )
                if (localVad.isSpeechDetected()) {
                    lastVoiceMs = elapsedMs
                }
                drainVad(localVad)
                // 静音自动结束：距上次语音活动超过 N 秒就收尾。
                // 走与手动停止同一路径（stop 会 flush VAD），句尾没吐完的语音不会丢。
                if (voiceAutoStop.getValue() &&
                    elapsedMs - lastVoiceMs >= voiceAutoStopSeconds.getValue() * 1000L
                ) {
                    mainHandler.post { stop() }
                    break
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "capture loop failed")
            mainHandler.post { onError(e.message ?: "capture failed") }
        }
    }

    private fun appendSessionPcm(samples: FloatArray, n: Int) {
        synchronized(pcmLock) {
            val room = sessionPcm.size - sessionPcmLen
            if (room <= 0) return
            val take = minOf(n, room)
            System.arraycopy(samples, 0, sessionPcm, sessionPcmLen, take)
            sessionPcmLen += take
        }
    }

    private fun snapshotPcm(): FloatArray = synchronized(pcmLock) {
        sessionPcm.copyOf(sessionPcmLen)
    }

    private fun pcmLen(): Int = synchronized(pcmLock) { sessionPcmLen }

    private fun enqueueStreamChunk(samples: FloatArray) {
        synchronized(streamQueue) { streamQueue.addLast(samples) }
        kickStreamWorker()
    }

    private fun kickStreamWorker() {
        synchronized(streamQueue) {
            if (streamInFlight) return
            streamInFlight = true
        }
        val sid = sessionId
        val job = scope.launch(recognizeDispatcher) {
            try {
                drainStreamQueue(sid)
            } finally {
                val more: Boolean
                synchronized(streamQueue) {
                    streamInFlight = false
                    more = streamQueue.isNotEmpty()
                }
                if (more && sid == sessionId) kickStreamWorker()
            }
        }
        synchronized(pendingRecognitions) { pendingRecognitions.add(job) }
    }

    private fun drainStreamQueue(sid: Int = sessionId) {
        while (true) {
            val chunk = synchronized(streamQueue) {
                if (streamQueue.isEmpty()) null else streamQueue.removeFirst()
            } ?: break
            if (chunk.isEmpty()) continue
            if (sid != sessionId) break
            if (liveTinyAsr) {
                publishStreamPreview(sid, VoiceTinyAsrRecognizer.accept(chunk))
            } else {
                val partial = VoiceStreamingRecognizer.accept(chunk)
                if (VoiceStreamingRecognizer.atEndpoint()) {
                    streamStable = VoiceStreamText.commitPartial(streamStable, partial)
                    VoiceStreamingRecognizer.reset()
                    publishStreamPreview(sid, streamStable)
                } else {
                    publishStreamPreview(sid, VoiceStreamText.join(streamStable, partial))
                }
            }
        }
    }

    private fun publishStreamPreview(sid: Int, text: String) {
        val corrected = VoiceContextCorrect.apply(sessionContext, text)
        if (corrected.isEmpty()) return
        sessionText = corrected
        mainHandler.post {
            if (sid == sessionId) onPartialText(corrected)
        }
    }

    /**
     * 流式模型没起来时的退路：SenseVoice 周期性重识别整段 PCM。
     */
    private fun maybeStreamPartial() {
        if (!recording) return
        if (AppPrefs.getInstance().voice.voiceAsrKind.getValue() != VoiceAsrKind.SenseVoice) return
        if (!micReceivingNotified) return
        val len = pcmLen()
        if (len < MIN_STREAM_SAMPLES) return
        if (len - lastStreamPcmLen < STREAM_INTERVAL_SAMPLES) return
        if (streamInFlight) return
        lastStreamPcmLen = len
        streamInFlight = true
        val samples = snapshotPcm()
        val sid = sessionId
        val job = scope.launch(recognizeDispatcher) {
            try {
                val text = VoiceRecognizer.recognize(samples)
                if (text == null) {
                    recognizeFailed = true
                    return@launch
                }
                if (sid != sessionId || text.isEmpty()) return@launch
                val corrected = VoiceContextCorrect.apply(sessionContext, text)
                if (corrected.isEmpty()) return@launch
                sessionText = corrected
                mainHandler.post {
                    if (sid == sessionId) onPartialText(corrected)
                }
            } finally {
                streamInFlight = false
            }
        }
        synchronized(pendingRecognitions) { pendingRecognitions.add(job) }
    }

    /** 滚动保留最近 [PRE_ROLL_SAMPLES] 个采样的前文（就地搬移，不分配）。 */
    private fun appendPreroll(samples: FloatArray, n: Int) {
        if (n >= PRE_ROLL_SAMPLES) {
            System.arraycopy(samples, n - PRE_ROLL_SAMPLES, prerollBuf, 0, PRE_ROLL_SAMPLES)
            prerollLen = PRE_ROLL_SAMPLES
            return
        }
        if (prerollLen + n > PRE_ROLL_SAMPLES) {
            val keep = PRE_ROLL_SAMPLES - n
            System.arraycopy(prerollBuf, prerollLen - keep, prerollBuf, 0, keep)
            prerollLen = keep
        }
        System.arraycopy(samples, 0, prerollBuf, prerollLen, n)
        prerollLen += n
    }

    /** VAD 只负责静音检测；切出的段丢掉，识别改走整段 PCM（流式预览 + 结束纠错）。 */
    private fun drainVad(localVad: Vad) {
        while (!localVad.empty()) {
            localVad.pop()
        }
    }

    private fun setState(newState: State) {
        state = newState
        mainHandler.post { onStateChanged(newState) }
    }

    /**
     * 从 [startIndex] 起依次尝试 [AUDIO_SOURCES]，返回第一个能 init+start 的录音器及其下标。
     */
    private fun openRecorderFrom(startIndex: Int): Pair<AudioRecord, Int>? {
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            throw IllegalStateException("AudioRecord getMinBufferSize=$minBuf")
        }
        val bufferSize = maxOf(minBuf * 2, SAMPLE_RATE / 5 * 2)
        var lastError: Exception? = null
        for (i in startIndex until AUDIO_SOURCES.size) {
            val source = AUDIO_SOURCES[i]
            try {
                val rec = AudioRecord(
                    source,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                )
                if (rec.state != AudioRecord.STATE_INITIALIZED) {
                    rec.release()
                    Timber.w("AudioRecord source=%d not initialized", source)
                    continue
                }
                try {
                    rec.startRecording()
                } catch (e: Exception) {
                    rec.release()
                    throw e
                }
                Timber.i("AudioRecord opened source=%d", source)
                audioSourceIndex = i
                return rec to i
            } catch (e: Exception) {
                lastError = e
                Timber.w(e, "AudioRecord source=%d failed", source)
            }
        }
        if (lastError != null) throw lastError
        return null
    }

    private fun swapRecorderIfPossible(
        current: AudioRecord,
        nextIndex: Int,
    ): Pair<AudioRecord, Int>? {
        if (nextIndex >= AUDIO_SOURCES.size) return null
        val opened = try {
            openRecorderFrom(nextIndex)
        } catch (e: Exception) {
            Timber.w(e, "AudioRecord fallback from index=%d failed", nextIndex)
            null
        } ?: return null
        releaseRecorder(current)
        recorder = opened.first
        audioSourceIndex = opened.second
        return opened
    }

    private fun releaseRecorder(rec: AudioRecord) {
        runCatching { rec.stop() }
        runCatching { rec.release() }
    }

    companion object {
        const val ERR_NO_AUDIO = "no audio"
        const val ERR_NO_SPEECH = "no speech"
        const val ERR_RECOGNIZE = "recognize failed"

        private const val SAMPLE_RATE = 16000
        private const val MIN_SEGMENT_SAMPLES = 400 // 25ms
        private const val PRE_ROLL_SAMPLES = 8000 // 0.5s
        private const val MAX_SESSION_MS = 120_000L
        private const val RECOGNIZER_IDLE_RELEASE_MS = 60_000L
        /** 首源近静音多久后换下一路（Elite 上 VOICE_RECOGNITION 常空）。 */
        private const val SILENCE_FALLBACK_MS = 1000L
        /** 整段 PCM 最长：SenseVoice 可攒久一点；Qwen 在 capture 里仍共用此上限（约 20s）。 */
        private const val MAX_SESSION_PCM_SAMPLES = SAMPLE_RATE * 20
        /** 至少约 0.3s 才值得整段兜底，避免误识别环境底噪。 */
        private const val MIN_FORCE_RECOGNIZE_SAMPLES = SAMPLE_RATE * 3 / 10
        /** 流式预览至少攒够约 0.6s 再开始识别。 */
        private const val MIN_STREAM_SAMPLES = SAMPLE_RATE * 6 / 10
        /** 流式重识别间隔约 0.8s。 */
        private const val STREAM_INTERVAL_SAMPLES = SAMPLE_RATE * 8 / 10

        /**
         * 录音源优先级：MIC 优先。Titan Elite 等 OEM 上 VOICE_RECOGNITION 常能 init
         * 却只吐近零采样，若排第一会白白丢掉开录后的前一秒。失败/静音再回退其它源。
         */
        private val AUDIO_SOURCES = intArrayOf(
            MediaRecorder.AudioSource.MIC,
            MediaRecorder.AudioSource.VOICE_RECOGNITION,
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            MediaRecorder.AudioSource.DEFAULT,
        )
    }
}

/**
 * 近静音判定与弱麦增益（与 AudioRecord 解耦，方便单测）。
 */
object VoiceCaptureSupport {
    /** float PCM 绝对值峰值；低于此视为「麦克风没进声」。 */
    const val SILENCE_PEAK = 0.01f

    /** 弱音目标峰值：抬到这附近再喂 VAD/ASR。 */
    const val TARGET_PEAK = 0.25f

    /** 最大增益，避免把底噪放大成「假语音」。 */
    const val MAX_GAIN = 8f

    fun isNearSilence(peakAbs: Float): Boolean = peakAbs < SILENCE_PEAK

    /**
     * 峰值落在 (静音, 目标) 之间时返回抬升倍率，否则 1。
     * 已够响（≥ 目标）不放大；近静音也不放大（换源逻辑另管）。
     */
    fun softGain(peakAbs: Float): Float {
        if (peakAbs < SILENCE_PEAK || peakAbs >= TARGET_PEAK) return 1f
        return (TARGET_PEAK / peakAbs).coerceAtMost(MAX_GAIN)
    }
}
