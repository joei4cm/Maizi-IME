/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

import org.fcitx.fcitx5.android.core.CandidateWord

/**
 * Rank candidates from the typed spelling and nearby spellings together.
 * A closer tap keeps the engine order; a farther alternate spelling sinks by its geometry cost.
 */
object SoftTouchRank {

    data class Hit(val word: CandidateWord, val spelling: String, val score: Float)

    fun merge(
        primarySpelling: String,
        primary: List<CandidateWord>,
        alternates: List<Pair<Float, List<CandidateWord>>>,
        alternateSpellings: List<String>,
        limit: Int = 16,
    ): List<Hit> {
        val best = LinkedHashMap<String, Hit>()
        fun consider(word: CandidateWord, spelling: String, score: Float) {
            if (word.text.isEmpty()) return
            val prev = best[word.text]
            if (prev == null || score < prev.score) best[word.text] = Hit(word, spelling, score)
        }
        primary.forEachIndexed { index, word -> consider(word, primarySpelling, index.toFloat()) }
        alternates.forEachIndexed { group, (cost, words) ->
            val spelling = alternateSpellings.getOrElse(group) { primarySpelling }
            // Geometry cost is a pixel score gap. One extra pixel sinks the word by one slot.
            val penalty = cost.coerceAtLeast(0f)
            words.forEachIndexed { index, word -> consider(word, spelling, penalty + index) }
        }
        return best.values.sortedBy { it.score }.take(limit)
    }
}
