/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.fcitx.fcitx5.android.core.CandidateWord

/**
 * On-screen candidate list merged from the typed spelling and nearby spellings.
 * Paging and selection read this while the engine itself still holds one spelling.
 */
object SoftTouchMerge {

    @Volatile
    var probing: Boolean = false

    @Volatile
    var showing: Boolean = false

    @Volatile
    var tail: String = ""

    @Volatile
    var words: Array<CandidateWord> = emptyArray()

    private val spellings = HashMap<String, String>()

    @Synchronized
    fun publish(primaryTail: String, hits: List<SoftTouchRank.Hit>) {
        tail = primaryTail
        words = hits.mapIndexed { index, hit ->
            hit.word.copy(label = (index + 1).toString())
        }.toTypedArray()
        spellings.clear()
        for (hit in hits) spellings[hit.word.text] = hit.spelling
        showing = words.isNotEmpty()
    }

    @Synchronized
    fun spellingOf(text: String): String? = spellings[text]

    @Synchronized
    fun clear() {
        showing = false
        tail = ""
        words = emptyArray()
        spellings.clear()
    }
}
