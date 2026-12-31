/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * Telegram TinyASR 的 JNI 入口。库加载失败时 [available] 为 false，调用方不要开始会话。
 */
object TinyAsrNative {

    val available: Boolean = try {
        System.loadLibrary("tinyasr_jni")
        true
    } catch (_: Throwable) {
        false
    }

    external fun nativeLoad(asrPath: String, vadPath: String): Boolean
    external fun nativeBegin(lang: String): Boolean
    external fun nativePush(pcm: FloatArray): String
    external fun nativeFinish(): String
    external fun nativeRelease()
}
