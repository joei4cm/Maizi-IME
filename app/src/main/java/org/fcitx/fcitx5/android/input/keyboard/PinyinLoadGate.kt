/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.fcitx.fcitx5.android.core.ChinesePinyinEngine

/**
 * Soft keyboard stays gray until the Chinese engine can take keys.
 * English and other non-Chinese input methods unlock as soon as fcitx is ready.
 * While locked, only the globe key may switch input method.
 */
object PinyinLoadGate {

    @Volatile
    var locked: Boolean = true
        private set

    fun update(locked: Boolean) {
        this.locked = locked
    }

    fun shouldLock(
        fcitxReady: Boolean,
        imeUniqueName: String,
        rimeApplying: Boolean,
        rimeMaintenance: Boolean,
    ): Boolean {
        if (!fcitxReady) return true
        if (imeUniqueName !in ChinesePinyinEngine.bundledNames) return false
        if (imeUniqueName == ChinesePinyinEngine.RIME) {
            return rimeApplying || rimeMaintenance
        }
        return rimeApplying
    }
}
