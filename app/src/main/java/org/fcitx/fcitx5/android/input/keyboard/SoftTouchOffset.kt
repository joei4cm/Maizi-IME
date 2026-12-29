/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import android.content.Context
import android.content.SharedPreferences

/**
 * Per-letter touch offset learned from taps that landed inside the key anchor.
 * The scoring center moves toward the user's usual contact point, clamped so a key
 * cannot drift onto its neighbor.
 */
object SoftTouchOffset {

    private const val PREFS = "soft_touch_offset"
    private const val ALPHA = 0.18f
    const val CLAMP_FRACTION = 0.22f

    private val dx = FloatArray(26)
    private val dy = FloatArray(26)
    private var prefs: SharedPreferences? = null

    fun load(context: Context) {
        if (prefs != null) return
        val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = sp
        for (i in 0 until 26) {
            val c = 'a' + i
            dx[i] = sp.getFloat("dx_$c", 0f)
            dy[i] = sp.getFloat("dy_$c", 0f)
        }
    }

    fun dx(letter: Char): Float = index(letter)?.let { dx[it] } ?: 0f

    fun dy(letter: Char): Float = index(letter)?.let { dy[it] } ?: 0f

    /**
     * [sampleDx]/[sampleDy] are touch minus the unshifted scoring center.
     * Ignored when the key size is unknown.
     */
    fun observe(letter: Char, sampleDx: Float, sampleDy: Float, keyWidth: Float, keyHeight: Float) {
        val i = index(letter) ?: return
        if (keyWidth <= 0f || keyHeight <= 0f) return
        dx[i] = clamp(dx[i] + (sampleDx - dx[i]) * ALPHA, keyWidth * CLAMP_FRACTION)
        dy[i] = clamp(dy[i] + (sampleDy - dy[i]) * ALPHA, keyHeight * CLAMP_FRACTION)
        prefs?.edit()
            ?.putFloat("dx_${letter.lowercaseChar()}", dx[i])
            ?.putFloat("dy_${letter.lowercaseChar()}", dy[i])
            ?.apply()
    }

    /** Test hook: drop learned offsets without touching disk. */
    fun resetForTest() {
        dx.fill(0f)
        dy.fill(0f)
        prefs = null
    }

    private fun index(letter: Char): Int? {
        val c = letter.lowercaseChar()
        if (c !in 'a'..'z') return null
        return c - 'a'
    }

    private fun clamp(value: Float, limit: Float): Float = value.coerceIn(-limit, limit)
}
