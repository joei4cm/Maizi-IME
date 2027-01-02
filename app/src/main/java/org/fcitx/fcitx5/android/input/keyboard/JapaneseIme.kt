/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.fcitx.fcitx5.android.core.FcitxAPI
import org.fcitx.fcitx5.android.core.KeyStates
import org.fcitx.fcitx5.android.core.RawConfig
import timber.log.Timber

/**
 * 内置日语（Anthy）。屏幕键盘只发按下，Anthy 的输入中预测原先只在抬起时跑，
 * 而且默认关闭。这里打开预测，并在每个软键盘按键后再补一次抬起。
 */
object JapaneseIme {
    const val UNIQUE_NAME = "anthy"

    @Volatile
    var active: Boolean = false
        private set

    fun mark(uniqueName: String) {
        active = uniqueName == UNIQUE_NAME
    }

    fun isJapanese(uniqueName: String): Boolean = uniqueName == UNIQUE_NAME

    suspend fun FcitxAPI.enablePrediction() {
        val raw = runCatching { getAddonConfig(UNIQUE_NAME) }.getOrNull() ?: return
        val cfg = raw.findByName("cfg") ?: raw
        val general = cfg.findByName("General") ?: findNamed(cfg, "General") ?: return
        val option = general.findByName("PredictOnInput") ?: general.getOrCreate("PredictOnInput")
        if (option.value.equals("True", ignoreCase = true)) return
        option.value = "True"
        runCatching { setAddonConfig(UNIQUE_NAME, cfg) }
            .onFailure { Timber.w(it, "enable Japanese prediction failed") }
    }

    suspend fun FcitxAPI.sendComposingKey(text: String, states: UInt = 0u, code: Int = 0) {
        sendKey(text, states, code)
        if (isJapanese(inputMethodEntryCached.uniqueName)) {
            sendKey(text, states, code, up = true)
        }
    }

    suspend fun FcitxAPI.sendComposingKey(sym: org.fcitx.fcitx5.android.core.KeySym, states: KeyStates) {
        sendKey(sym, states)
        if (isJapanese(inputMethodEntryCached.uniqueName)) {
            sendKey(sym, states, up = true)
        }
    }

    private fun findNamed(node: RawConfig, name: String): RawConfig? {
        node.findByName(name)?.let { return it }
        node.subItems?.forEach { child ->
            findNamed(child, name)?.let { return it }
        }
        return null
    }
}
