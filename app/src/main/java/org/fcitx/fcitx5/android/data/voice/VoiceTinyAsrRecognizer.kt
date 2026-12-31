/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import timber.log.Timber
import java.util.Locale

/**
 * TinyASR 流式识别。音频一块块喂进去，[accept] 返回当前预览；[finish] 做整句收尾。
 */
object VoiceTinyAsrRecognizer {

    private var loaded = false
    private var snapshot = VoiceTinyAsrEvents.Snapshot()

    @Synchronized
    fun load(): Boolean {
        if (loaded) return true
        if (!TinyAsrNative.available) return false
        if (!VoiceModelManager.isReady(VoiceAsrKind.TinyAsr)) return false
        return try {
            loaded = TinyAsrNative.nativeLoad(
                VoiceModelManager.tinyAsrModelFile.absolutePath,
                VoiceModelManager.tinyAsrVadFile.absolutePath,
            )
            loaded
        } catch (e: Throwable) {
            Timber.e(e, "failed to load TinyASR")
            release()
            false
        }
    }

    @Synchronized
    fun begin(): Boolean {
        if (!load()) return false
        snapshot = VoiceTinyAsrEvents.Snapshot()
        return try {
            TinyAsrNative.nativeBegin(language())
        } catch (e: Throwable) {
            Timber.e(e, "failed to start TinyASR session")
            false
        }
    }

    @Synchronized
    fun accept(samples: FloatArray): String {
        if (samples.isEmpty()) return preview()
        return try {
            snapshot = VoiceTinyAsrEvents.apply(snapshot, TinyAsrNative.nativePush(samples))
            preview()
        } catch (e: Throwable) {
            Timber.e(e, "TinyASR decode failed")
            preview()
        }
    }

    @Synchronized
    fun finish(): String {
        return try {
            snapshot = VoiceTinyAsrEvents.apply(snapshot, TinyAsrNative.nativeFinish())
            preview()
        } catch (e: Throwable) {
            Timber.e(e, "TinyASR finish failed")
            preview()
        }
    }

    @Synchronized
    fun release() {
        if (TinyAsrNative.available) {
            runCatching { TinyAsrNative.nativeRelease() }
        }
        loaded = false
        snapshot = VoiceTinyAsrEvents.Snapshot()
    }

    private fun preview(): String = VoiceMixedText.normalize(snapshot.preview)

    /** 中文模型同时带简体和繁体，按系统字形选。 */
    internal fun language(locale: Locale = Locale.getDefault()): String {
        val script = locale.script
        val country = locale.country
        val hant = script.equals("Hant", ignoreCase = true) ||
            country.equals("TW", ignoreCase = true) ||
            country.equals("HK", ignoreCase = true) ||
            country.equals("MO", ignoreCase = true)
        return if (hant) "zh-Hant" else "zh-Hans"
    }
}
