/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

/**
 * 罗马字自动纠错。当前这截还拼不成任何罗马字，且换成旁边一个键后恰好能拼上，
 * 才改那一个字母。已经能拼的不改，避免把用户想打的音节换掉。
 */
object JapaneseRomajiCorrector {

    private val pending = StringBuilder()

    private val rules: Set<String> get() = RULES

    private val neighbors: Map<Char, CharArray> = mapOf(
        'q' to charArrayOf('w', 'a'),
        'w' to charArrayOf('q', 'e', 'a', 's'),
        'e' to charArrayOf('w', 'r', 's', 'd'),
        'r' to charArrayOf('e', 't', 'd', 'f'),
        't' to charArrayOf('r', 'y', 'f', 'g'),
        'y' to charArrayOf('t', 'u', 'g', 'h'),
        'u' to charArrayOf('y', 'i', 'h', 'j'),
        'i' to charArrayOf('u', 'o', 'j', 'k'),
        'o' to charArrayOf('i', 'p', 'k', 'l'),
        'p' to charArrayOf('o', 'l'),
        'a' to charArrayOf('q', 'w', 's', 'z'),
        's' to charArrayOf('a', 'd', 'w', 'e', 'z', 'x'),
        'd' to charArrayOf('s', 'f', 'e', 'r', 'x', 'c'),
        'f' to charArrayOf('d', 'g', 'r', 't', 'c', 'v'),
        'g' to charArrayOf('f', 'h', 't', 'y', 'v', 'b'),
        'h' to charArrayOf('g', 'j', 'y', 'u', 'b', 'n'),
        'j' to charArrayOf('h', 'k', 'u', 'i', 'n', 'm'),
        'k' to charArrayOf('j', 'l', 'i', 'o', 'm'),
        'l' to charArrayOf('k', 'o', 'p'),
        'z' to charArrayOf('a', 's', 'x'),
        'x' to charArrayOf('z', 'c', 's', 'd'),
        'c' to charArrayOf('x', 'v', 'd', 'f'),
        'v' to charArrayOf('c', 'b', 'f', 'g'),
        'b' to charArrayOf('v', 'n', 'g', 'h'),
        'n' to charArrayOf('b', 'm', 'h', 'j'),
        'm' to charArrayOf('n', 'j', 'k'),
    )

    fun clear() {
        pending.setLength(0)
    }

    fun onBackspace() {
        if (pending.isNotEmpty()) pending.setLength(pending.length - 1)
    }

    /** 非字母键结束当前罗马字片段。 */
    fun onBreak() {
        pending.setLength(0)
    }

    fun correctLetter(raw: Char): Char {
        val letter = raw.lowercaseChar()
        if (letter !in 'a'..'z') {
            onBreak()
            return raw
        }
        closeFinishedSyllable(letter)
        val chosen = choose(letter)
        pending.append(chosen)
        settle()
        return if (raw.isUpperCase()) chosen.uppercaseChar() else chosen
    }

    internal fun pendingForTest(): String = pending.toString()

    private fun closeFinishedSyllable(letter: Char) {
        val text = pending.toString()
        if (text.isEmpty() || continues(text + letter)) return
        if (text in rules && !canExtend(text)) pending.setLength(0)
        else if (text in rules && !continues(text + letter)) {
            // ka 已经能成音节，下一个字母接不上时先收掉，再看新字母。
            pending.setLength(0)
        }
    }

    private fun choose(letter: Char): Char {
        if (continues(pending.toString() + letter)) return letter
        val nearby = neighbors[letter] ?: return letter
        val hits = nearby.filter { neighbor ->
            continues(pending.toString() + neighbor)
        }.distinct()
        return if (hits.size == 1) hits[0] else letter
    }

    private fun continues(fragment: String): Boolean =
        fragment.isEmpty() || rules.any { it.startsWith(fragment) }

    private fun settle() {
        val text = pending.toString()
        if (text in rules && !canExtend(text)) pending.setLength(0)
    }

    private fun longestCompletePrefix(text: String): String? {
        var best: String? = null
        for (rule in rules) {
            if (text.startsWith(rule) && (best == null || rule.length > best.length)) {
                best = rule
            }
        }
        return best
    }

    private fun canExtend(rule: String): Boolean =
        rules.any { it.length > rule.length && it.startsWith(rule) }

    internal fun isValidPrefix(text: String): Boolean {
        if (text.isEmpty()) return true
        if (rules.any { it.startsWith(text) }) return true
        val consumed = longestCompletePrefix(text) ?: return false
        return isValidPrefix(text.substring(consumed.length))
    }

    private val RULES = setOf(
        "-", "a", "i", "u", "e", "o",
        "xa", "xi", "xu", "xe", "xo", "la", "li", "lu", "le", "lo",
        "wi", "we", "wha", "whi", "whe", "who",
        "va", "vi", "vu", "ve", "vo",
        "ka", "ki", "ku", "ke", "ko", "ga", "gi", "gu", "ge", "go",
        "kya", "kyi", "kyu", "kye", "kyo", "gya", "gyi", "gyu", "gye", "gyo",
        "sa", "si", "su", "se", "so", "za", "zi", "zu", "ze", "zo",
        "sya", "syi", "syu", "sye", "syo", "sha", "shi", "shu", "she", "sho",
        "zya", "zyi", "zyu", "zye", "zyo", "ja", "jya", "ji", "jyi", "ju", "jyu",
        "je", "jye", "jo", "jyo",
        "ta", "ti", "tu", "tsu", "te", "to", "da", "di", "du", "de", "do",
        "xtu", "xtsu", "ltu", "ltsu",
        "tya", "tyi", "tyu", "tye", "tyo", "cha", "chi", "chu", "che", "cho",
        "dya", "dyi", "dyu", "dye", "dyo",
        "tha", "thi", "thu", "the", "tho", "dha", "dhi", "dhu", "dhe", "dho",
        "na", "ni", "nu", "ne", "no", "nya", "nyi", "nyu", "nye", "nyo",
        "ha", "hi", "hu", "fu", "he", "ho",
        "ba", "bi", "bu", "be", "bo", "pa", "pi", "pu", "pe", "po",
        "hya", "hyi", "hyu", "hye", "hyo", "bya", "byi", "byu", "bye", "byo",
        "pya", "pyi", "pyu", "pye", "pyo",
        "fa", "fi", "fu", "fe", "fo",
        "ma", "mi", "mu", "me", "mo", "mya", "myi", "myu", "mye", "myo",
        "lya", "xya", "ya", "lyu", "xyu", "yu", "lyo", "xyo", "yo",
        "ra", "ri", "ru", "re", "ro", "rya", "ryi", "ryu", "rye", "ryo",
        "xwa", "wa", "wo", "n'", "nn", "n", "wyi", "wye",
        "ca", "ci", "cu", "ce", "co", "cya", "cyi", "cyu", "cye", "cyo",
        "kwa", "kwi", "kwu", "kwe", "kwo", "gwa",
        "kk", "gg", "ss", "zz", "jj", "tt", "dd", "hh", "ff", "bb", "pp",
        "mm", "yy", "rr", "ww", "cc", "vv", "xx",
    )
}
