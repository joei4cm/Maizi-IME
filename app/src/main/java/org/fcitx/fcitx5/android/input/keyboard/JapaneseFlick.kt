/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.keyboard

/**
 * 日语十二键滑动：点按出该行第一个假名，向左、上、右、下滑出其余假名。
 * 输出罗马字，交给默认的 Anthy 罗马字模式。
 */
object JapaneseFlick {

    enum class Direction { Tap, Left, Up, Right, Down }

    enum class Modifier { Cycle, Small, Dakuten, Handakuten }

    data class Key(
        val tap: String,
        val left: String = "",
        val up: String = "",
        val right: String = "",
        val down: String = "",
    ) {
        fun kana(direction: Direction): String {
            val picked = when (direction) {
                Direction.Tap -> tap
                Direction.Left -> left
                Direction.Up -> up
                Direction.Right -> right
                Direction.Down -> down
            }
            return picked.ifEmpty { tap }
        }

        fun hint(): String = listOf(left, up, right, down).filter { it.isNotEmpty() }.joinToString("")

        fun popup(): Array<String> =
            listOf(tap, left, up, right, down).filter { it.isNotEmpty() }.distinct().toTypedArray()
    }

    data class Stroke(val backspaces: Int, val romaji: String)

    val rows: List<List<Key>> = listOf(
        listOf(
            Key("あ", "い", "う", "え", "お"),
            Key("か", "き", "く", "け", "こ"),
            Key("さ", "し", "す", "せ", "そ"),
        ),
        listOf(
            Key("た", "ち", "つ", "て", "と"),
            Key("な", "に", "ぬ", "ね", "の"),
            Key("は", "ひ", "ふ", "へ", "ほ"),
        ),
        listOf(
            Key("ま", "み", "む", "め", "も"),
            Key("や", "「", "ゆ", "」", "よ"),
            Key("ら", "り", "る", "れ", "ろ"),
        ),
        listOf(
            Key("小゛゜"),
            Key("わ", "を", "ん", "ー"),
            Key("、", "。", "？", "！"),
        ),
    )

    fun direction(dx: Float, dy: Float, threshold: Float): Direction {
        if (dx * dx + dy * dy < threshold * threshold) return Direction.Tap
        return if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
            if (dx < 0) Direction.Left else Direction.Right
        } else {
            if (dy < 0) Direction.Up else Direction.Down
        }
    }

    private val morae = ArrayList<String>()

    fun clear() {
        morae.clear()
    }

    fun onBackspace() {
        if (morae.isNotEmpty()) morae.removeAt(morae.lastIndex)
    }

    fun typeKana(kana: String): Stroke {
        val romaji = romajiOf(kana)
        if (kana.length == 1 && isMora(kana)) {
            morae.add(kana)
        } else {
            morae.clear()
        }
        return Stroke(0, romaji)
    }

    fun modify(kind: Modifier): Stroke? {
        if (morae.isEmpty()) return null
        val smallTail = morae.size >= 2 && isSmall(morae.last())
        val index = if (smallTail) morae.lastIndex - 1 else morae.lastIndex
        val current = morae[index]
        val next = when (kind) {
            Modifier.Cycle -> cycle(current) ?: return null
            Modifier.Small -> smallOf(current) ?: return null
            Modifier.Dakuten -> dakutenOf(current) ?: return null
            Modifier.Handakuten -> handakutenOf(current) ?: return null
        }
        if (next == current) return null
        morae[index] = next
        val rewritten = morae.subList(index, morae.size).joinToString("") { romajiOf(it) }
        return Stroke(morae.size - index, rewritten)
    }

    internal fun moraeForTest(): List<String> = morae.toList()

    fun romajiOf(kana: String): String = ROMAJI[kana] ?: kana

    private fun isMora(kana: String): Boolean = kana in ROMAJI && kana[0] in '\u3041'..'\u3096' || kana == "ー"

    private fun isSmall(kana: String): Boolean = kana in SMALLS

    private fun cycle(kana: String): String? = CYCLE[kana]

    private fun dakutenOf(kana: String): String? = DAKUTEN[kana] ?: if (kana in DAKUTEN.values) undaku(kana) else null

    private fun handakutenOf(kana: String): String? = HANDAKU[kana]

    private fun smallOf(kana: String): String? = SMALL[kana] ?: SMALL.entries.firstOrNull { it.value == kana }?.key

    private fun undaku(kana: String): String? =
        DAKUTEN.entries.firstOrNull { it.value == kana }?.key

    private val SMALLS = setOf("ぁ", "ぃ", "ぅ", "ぇ", "ぉ", "っ", "ゃ", "ゅ", "ょ", "ゎ")

    private val DAKUTEN = mapOf(
        "か" to "が", "き" to "ぎ", "く" to "ぐ", "け" to "げ", "こ" to "ご",
        "さ" to "ざ", "し" to "じ", "す" to "ず", "せ" to "ぜ", "そ" to "ぞ",
        "た" to "だ", "ち" to "ぢ", "つ" to "づ", "て" to "で", "と" to "ど",
        "は" to "ば", "ひ" to "び", "ふ" to "ぶ", "へ" to "べ", "ほ" to "ぼ",
    )

    private val HANDAKU = mapOf(
        "は" to "ぱ", "ひ" to "ぴ", "ふ" to "ぷ", "へ" to "ぺ", "ほ" to "ぽ",
        "ば" to "ぱ", "び" to "ぴ", "ぶ" to "ぷ", "べ" to "ぺ", "ぼ" to "ぽ",
    )

    private val SMALL = mapOf(
        "あ" to "ぁ", "い" to "ぃ", "う" to "ぅ", "え" to "ぇ", "お" to "ぉ",
        "つ" to "っ", "や" to "ゃ", "ゆ" to "ゅ", "よ" to "ょ", "わ" to "ゎ",
    )

    private val CYCLE = mapOf(
        "あ" to "ぁ", "ぁ" to "あ",
        "い" to "ぃ", "ぃ" to "い",
        "う" to "ぅ", "ぅ" to "ゔ", "ゔ" to "う",
        "え" to "ぇ", "ぇ" to "え",
        "お" to "ぉ", "ぉ" to "お",
        "か" to "が", "が" to "か",
        "き" to "ぎ", "ぎ" to "き",
        "く" to "ぐ", "ぐ" to "く",
        "け" to "げ", "げ" to "け",
        "こ" to "ご", "ご" to "こ",
        "さ" to "ざ", "ざ" to "さ",
        "し" to "じ", "じ" to "し",
        "す" to "ず", "ず" to "す",
        "せ" to "ぜ", "ぜ" to "せ",
        "そ" to "ぞ", "ぞ" to "そ",
        "た" to "だ", "だ" to "た",
        "ち" to "ぢ", "ぢ" to "ち",
        "つ" to "っ", "っ" to "づ", "づ" to "つ",
        "て" to "で", "で" to "て",
        "と" to "ど", "ど" to "と",
        "は" to "ば", "ば" to "ぱ", "ぱ" to "は",
        "ひ" to "び", "び" to "ぴ", "ぴ" to "ひ",
        "ふ" to "ぶ", "ぶ" to "ぷ", "ぷ" to "ふ",
        "へ" to "べ", "べ" to "ぺ", "ぺ" to "へ",
        "ほ" to "ぼ", "ぼ" to "ぽ", "ぽ" to "ほ",
        "や" to "ゃ", "ゃ" to "や",
        "ゆ" to "ゅ", "ゅ" to "ゆ",
        "よ" to "ょ", "ょ" to "よ",
        "わ" to "ゎ", "ゎ" to "わ",
    )

    private val ROMAJI = mapOf(
        "あ" to "a", "い" to "i", "う" to "u", "え" to "e", "お" to "o",
        "ぁ" to "xa", "ぃ" to "xi", "ぅ" to "xu", "ぇ" to "xe", "ぉ" to "xo",
        "か" to "ka", "き" to "ki", "く" to "ku", "け" to "ke", "こ" to "ko",
        "が" to "ga", "ぎ" to "gi", "ぐ" to "gu", "げ" to "ge", "ご" to "go",
        "さ" to "sa", "し" to "shi", "す" to "su", "せ" to "se", "そ" to "so",
        "ざ" to "za", "じ" to "ji", "ず" to "zu", "ぜ" to "ze", "ぞ" to "zo",
        "た" to "ta", "ち" to "chi", "つ" to "tsu", "て" to "te", "と" to "to",
        "だ" to "da", "ぢ" to "di", "づ" to "du", "で" to "de", "ど" to "do",
        "っ" to "xtu",
        "な" to "na", "に" to "ni", "ぬ" to "nu", "ね" to "ne", "の" to "no",
        "は" to "ha", "ひ" to "hi", "ふ" to "fu", "へ" to "he", "ほ" to "ho",
        "ば" to "ba", "び" to "bi", "ぶ" to "bu", "べ" to "be", "ぼ" to "bo",
        "ぱ" to "pa", "ぴ" to "pi", "ぷ" to "pu", "ぺ" to "pe", "ぽ" to "po",
        "ま" to "ma", "み" to "mi", "む" to "mu", "め" to "me", "も" to "mo",
        "や" to "ya", "ゆ" to "yu", "よ" to "yo",
        "ゃ" to "xya", "ゅ" to "xyu", "ょ" to "xyo",
        "ら" to "ra", "り" to "ri", "る" to "ru", "れ" to "re", "ろ" to "ro",
        "わ" to "wa", "を" to "wo", "ん" to "nn", "ゎ" to "xwa",
        "ゔ" to "vu", "ー" to "-",
        "、" to ",", "。" to ".", "？" to "?", "！" to "!",
        "「" to "[", "」" to "]",
    )
}
