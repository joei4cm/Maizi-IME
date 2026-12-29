/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

/**
 * Per-tap letter lattice for soft 26-key pinyin.
 *
 * A tap keeps the chosen letter and, when the finger was off the key center, the runner-up
 * letter and how much farther that runner-up was. If the typed tail cannot be read as pinyin,
 * [correction] swaps the cheapest alternates until the tail is reachable again.
 */
object SoftTouchLattice {

    data class Stroke(
        val primary: Char,
        val alternate: Char? = null,
        /** Extra geometric cost of [alternate] versus [primary]. Ignored when [alternate] is null. */
        val alternateCost: Float = 0f,
    )

    private val strokes = ArrayList<Stroke>(24)

    /** While a correction is retyping, a transient empty preedit must not drop the lattice. */
    @Volatile
    var hold: Boolean = false

    @Synchronized
    fun clear() {
        if (hold) return
        strokes.clear()
    }

    @Synchronized
    fun noteBackspace() {
        if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
    }

    @Synchronized
    fun note(stroke: Stroke) {
        val primary = stroke.primary.lowercaseChar()
        if (primary !in 'a'..'z') return
        val alt = stroke.alternate?.lowercaseChar()?.takeIf { it in 'a'..'z' && it != primary }
        strokes.add(Stroke(primary, alt, stroke.alternateCost.coerceAtLeast(0f)))
        if (strokes.size > 32) strokes.removeAt(0)
    }

    /** Replace the lattice with an already chosen string (after a correction rewrite). */
    @Synchronized
    fun replaceWith(text: String) {
        strokes.clear()
        for (c in text.lowercase()) {
            if (c in 'a'..'z') strokes.add(Stroke(c))
        }
    }

    @Synchronized
    fun text(): String = buildString(strokes.size) {
        for (s in strokes) append(s.primary)
    }

    data class Alternate(val spelling: String, val cost: Float)

    /**
     * Other reachable spellings of a tail that is already pinyin. One letter differs, and that
     * letter was the runner-up of an off-center tap. Cheapest geometry cost first, at most two.
     */
    @Synchronized
    fun alternateSpellings(tail: String): List<Alternate> {
        val clean = tail.lowercase()
        if (clean.isEmpty() || text() != clean || !SoftPinyinPrefix.isReachableTail(clean)) {
            return emptyList()
        }
        val found = ArrayList<Alternate>(2)
        for (i in strokes.indices) {
            val alt = strokes[i].alternate ?: continue
            val chars = CharArray(strokes.size) { strokes[it].primary }
            chars[i] = alt
            val spelling = String(chars)
            if (spelling != clean && SoftPinyinPrefix.isReachableTail(spelling)) {
                found.add(Alternate(spelling, strokes[i].alternateCost))
            }
        }
        return found.sortedBy { it.cost }.take(2)
    }

    /**
     * Corrected tail, or null when [tail] is already reachable, the lattice does not match
     * [tail], or no alternate spelling is reachable.
     *
     * Tries one substitution first, then two, cheapest geometry cost wins.
     */
    @Synchronized
    fun correction(tail: String): String? {
        val clean = tail.lowercase()
        if (clean.isEmpty() || text() != clean) return null
        if (SoftPinyinPrefix.isReachableTail(clean)) return null
        bestBySubstitutions(1)?.let { return it }
        return bestBySubstitutions(2)
    }

    private fun bestBySubstitutions(count: Int): String? {
        val uncertain = strokes.indices.filter { strokes[it].alternate != null }
        if (uncertain.size < count) return null
        var best: String? = null
        var bestCost = Float.POSITIVE_INFINITY
        val pick = IntArray(count)
        fun search(start: Int, depth: Int) {
            if (depth == count) {
                val chars = CharArray(strokes.size) { strokes[it].primary }
                var cost = 0f
                for (k in 0 until count) {
                    val i = pick[k]
                    chars[i] = strokes[i].alternate!!
                    cost += strokes[i].alternateCost
                }
                val candidate = String(chars)
                if (cost < bestCost && SoftPinyinPrefix.isReachableTail(candidate)) {
                    bestCost = cost
                    best = candidate
                }
                return
            }
            for (j in start..uncertain.size - (count - depth)) {
                pick[depth] = uncertain[j]
                search(j + 1, depth + 1)
            }
        }
        search(0, 0)
        return best
    }
}
