/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

/** Last soft-key hit, consumed when the letter is actually typed. */
object SoftTouchHit {

    data class Sample(
        val letter: Char,
        val alternate: Char?,
        val alternateCost: Float,
        val confident: Boolean,
        val sampleDx: Float,
        val sampleDy: Float,
        val keyWidth: Float,
        val keyHeight: Float,
    )

    @Volatile
    var pending: Sample? = null

    fun consume(letter: Char): Sample? {
        val sample = pending ?: return null
        pending = null
        return sample.takeIf { it.letter == letter.lowercaseChar() }
    }
}
