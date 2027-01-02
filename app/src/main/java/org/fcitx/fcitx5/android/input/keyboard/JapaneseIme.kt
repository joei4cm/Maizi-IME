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
 * 而且默认关闭。变换候选也要按两次空格才出现。这里打开预测，并把候选改成
 * 第一次空格就显示；每个软键盘按键后再补一次抬起。
 */
object JapaneseIme {
    const val UNIQUE_NAME = "anthy"
    const val PREDICT_ON_INPUT = "PredictOnInput"
    const val TRIGGERS_TO_SHOW_CANDIDATES = "NTriggersToShowCandWin"

    @Volatile
    var active: Boolean = false
        private set

    @Volatile
    private var phoneDefaultsApplied = false

    fun mark(uniqueName: String) {
        active = uniqueName == UNIQUE_NAME
    }

    fun isJapanese(uniqueName: String): Boolean = uniqueName == UNIQUE_NAME

    /**
     * 把手机上需要的 Anthy 选项写进 [cfg]。已经是目标值时返回 false。
     * 候选窗阈值必须是 1：写成 0 时引擎仍会把列表藏起来。
     */
    fun applyPhoneDefaults(cfg: RawConfig): Boolean {
        val general = cfg.findByName("General") ?: findNamed(cfg, "General") ?: return false
        var changed = false
        val predict = general.findByName(PREDICT_ON_INPUT) ?: general.getOrCreate(PREDICT_ON_INPUT)
        if (!predict.value.equals("True", ignoreCase = true)) {
            predict.value = "True"
            changed = true
        }
        val triggers = general.findByName(TRIGGERS_TO_SHOW_CANDIDATES)
            ?: general.getOrCreate(TRIGGERS_TO_SHOW_CANDIDATES)
        if (triggers.value != "1") {
            triggers.value = "1"
            changed = true
        }
        return changed
    }

    suspend fun FcitxAPI.enablePrediction() {
        if (phoneDefaultsApplied) return
        val raw = runCatching { getAddonConfig(UNIQUE_NAME) }.getOrNull()
        val cfg = raw?.findByName("cfg")
        if (cfg == null) {
            Timber.w("anthy config missing; retry Japanese prediction later")
            return
        }
        val general = cfg.findByName("General") ?: findNamed(cfg, "General")
        if (general == null) {
            Timber.w("anthy General config missing; retry Japanese prediction later")
            return
        }
        if (applyPhoneDefaults(cfg)) {
            val saved = runCatching { setAddonConfig(UNIQUE_NAME, cfg) }
            if (saved.isFailure) {
                Timber.w(saved.exceptionOrNull(), "enable Japanese prediction failed")
                return
            }
        }
        phoneDefaultsApplied = true
    }

    private fun FcitxAPI.composingJapanese(): Boolean =
        active || isJapanese(inputMethodEntryCached.uniqueName)

    suspend fun FcitxAPI.sendComposingKey(text: String, states: UInt = 0u, code: Int = 0) {
        sendKey(text, states, code)
        if (composingJapanese()) {
            sendKey(text, states, code, up = true)
        }
    }

    suspend fun FcitxAPI.sendComposingKey(sym: org.fcitx.fcitx5.android.core.KeySym, states: KeyStates) {
        sendKey(sym, states)
        if (composingJapanese()) {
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
