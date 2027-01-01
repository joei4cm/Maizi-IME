/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import timber.log.Timber

/**
 * TinyASR 流式识别。音频一块块喂进去，[accept] 返回当前预览；[finish] 做整句收尾。
 * 语言选自动时，先按系统语言边说边出字，语种听清后再决定要不要换模型重认。
 */
object VoiceTinyAsrRecognizer {

    private var loaded = false
    private var loadedPack = ""
    private var lidLoaded = false
    private var snapshot = VoiceTinyAsrEvents.Snapshot()
    private var detecting = false
    private var sessionOpen = false
    private var sessionLang = VoiceTinyAsrLang.ZhHans
    private var pending = FloatArray(16000 * 4)
    private var pendingLen = 0
    private var checkedThroughMs = 0

    @Synchronized
    fun load(): Boolean {
        if (!TinyAsrNative.available) return false
        if (!VoiceModelManager.isReady(VoiceAsrKind.TinyAsr)) return false
        if (VoiceModelManager.tinyAsrAuto() && !lidLoaded) {
            lidLoaded = try {
                TinyAsrNative.nativeLidLoad(
                    VoiceModelManager.tinyAsrLidFile.absolutePath,
                    VoiceModelManager.tinyAsrVadFile.absolutePath,
                )
            } catch (e: Throwable) {
                Timber.e(e, "failed to load tinylid")
                false
            }
        }
        return loadPack(VoiceModelManager.tinyAsrPack())
    }

    @Synchronized
    fun begin(): Boolean {
        if (!load()) return false
        snapshot = VoiceTinyAsrEvents.Snapshot()
        pendingLen = 0
        checkedThroughMs = 0
        detecting = false
        sessionOpen = false
        if (!startSession(VoiceModelManager.tinyAsrLanguage())) return false
        if (VoiceModelManager.tinyAsrAuto() && lidLoaded) detecting = true
        return true
    }

    @Synchronized
    fun accept(samples: FloatArray): String {
        if (samples.isEmpty()) return preview()
        if (!detecting) return push(samples)
        appendPending(samples)
        // 检测期间也把声音送进当前语言，预览跟着说话走。
        push(samples)
        maybeDetect(force = false)
        return preview()
    }

    @Synchronized
    fun finish(): String {
        if (detecting) maybeDetect(force = true)
        detecting = false
        pendingLen = 0
        return try {
            snapshot = VoiceTinyAsrEvents.apply(snapshot, TinyAsrNative.nativeFinish())
            sessionOpen = false
            preview()
        } catch (e: Throwable) {
            Timber.e(e, "TinyASR finish failed")
            sessionOpen = false
            preview()
        }
    }

    @Synchronized
    fun release() {
        if (TinyAsrNative.available) {
            runCatching { TinyAsrNative.nativeRelease() }
        }
        loaded = false
        loadedPack = ""
        lidLoaded = false
        detecting = false
        sessionOpen = false
        pendingLen = 0
        checkedThroughMs = 0
        snapshot = VoiceTinyAsrEvents.Snapshot()
    }

    private fun loadPack(pack: String): Boolean {
        if (loaded && loadedPack == pack) return true
        val model = VoiceModelManager.tinyAsrPackFile(pack)
        if (model.length() < VoiceAsrReady.TINYASR_MODEL_MIN_BYTES) return false
        return try {
            loaded = TinyAsrNative.nativeLoad(
                model.absolutePath,
                VoiceModelManager.tinyAsrVadFile.absolutePath,
            )
            loadedPack = if (loaded) pack else ""
            sessionOpen = false
            loaded
        } catch (e: Throwable) {
            Timber.e(e, "failed to load TinyASR pack %s", pack)
            loaded = false
            loadedPack = ""
            sessionOpen = false
            false
        }
    }

    private fun startSession(lang: VoiceTinyAsrLang): Boolean {
        var chosen = lang
        if (!VoiceModelManager.ensureTinyAsrPack(chosen.pack) || !loadPack(chosen.pack)) {
            chosen = VoiceModelManager.tinyAsrLanguage()
            if (!loadPack(chosen.pack)) {
                sessionOpen = false
                return false
            }
        }
        snapshot = VoiceTinyAsrEvents.Snapshot()
        sessionOpen = try {
            TinyAsrNative.nativeBegin(chosen.code)
        } catch (e: Throwable) {
            Timber.e(e, "failed to start TinyASR session")
            false
        }
        if (sessionOpen) sessionLang = chosen
        return sessionOpen
    }

    private fun maybeDetect(force: Boolean) {
        val audio = pending.copyOf(pendingLen)
        val speechMs = try {
            TinyAsrNative.nativeLidSpeechMs(audio)
        } catch (e: Throwable) {
            Timber.e(e, "tinylid speech failed")
            0
        }
        if (!force) {
            val step = VoiceTinyAsrLid.dueStep(speechMs, checkedThroughMs) ?: return
            checkedThroughMs = step
        }
        val guess = try {
            VoiceTinyAsrLid.parse(
                TinyAsrNative.nativeLidDetect(audio, VoiceTinyAsrLid.candidates()),
            )
        } catch (e: Throwable) {
            Timber.e(e, "tinylid detect failed")
            null
        }
        val take = when {
            guess == null -> false
            force -> guess.p >= VoiceTinyAsrLid.FINISH_MIN_P
            else -> VoiceTinyAsrLid.sureEnough(speechMs, guess.p)
        }
        if (!take) {
            if (force) {
                detecting = false
                pendingLen = 0
            }
            return
        }
        val lang = VoiceTinyAsrLid.languageOf(guess!!.code)
        Timber.i("tinylid picked %s p=%s speechMs=%s", lang.code, guess.p, speechMs)
        detecting = false
        if (!VoiceTinyAsrLid.needsNewSession(sessionLang, lang) && sessionOpen) {
            pendingLen = 0
            return
        }
        val previous = sessionLang
        if (!startSession(lang)) {
            // 新语言没起来时，把刚才的预览用原来的语言补回来。
            if (startSession(previous)) replayPending()
            pendingLen = 0
            return
        }
        replayPending()
    }

    private fun replayPending() {
        if (pendingLen <= 0) return
        val audio = pending.copyOf(pendingLen)
        pendingLen = 0
        push(audio)
    }

    private fun push(samples: FloatArray): String {
        if (!sessionOpen) return preview()
        return try {
            snapshot = VoiceTinyAsrEvents.apply(snapshot, TinyAsrNative.nativePush(samples))
            preview()
        } catch (e: Throwable) {
            Timber.e(e, "TinyASR decode failed")
            preview()
        }
    }

    private fun appendPending(samples: FloatArray) {
        val need = pendingLen + samples.size
        if (need > pending.size) {
            var cap = pending.size
            while (cap < need) cap *= 2
            pending = pending.copyOf(cap)
        }
        System.arraycopy(samples, 0, pending, pendingLen, samples.size)
        pendingLen += samples.size
    }

    private fun preview(): String = VoiceMixedText.normalize(snapshot.preview)
}
