/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.translation

import org.fcitx.fcitx5.android.utils.appContext
import timber.log.Timber
import java.util.concurrent.atomic.AtomicReference

/**
 * 本地释义表。
 *
 * `translation/zh_ja_en_gloss.tsv`：`原文\t英文[\t日文]`
 * - 中文词：forward 查英/日
 * - 英文：reverse 反查原文
 *
 * `translation/ja_zh_en_gloss.tsv`：`日文\t中文\t英文`
 * 日文候选按原文反查中文和英文。中文表里的日文列也会补进这张反查表。
 */
object TranslationGloss {

    data class Entry(val en: String?, val ja: String?)

    data class JaSense(val zh: String, val en: String?)

    private const val ASSET = "translation/zh_ja_en_gloss.tsv"
    private const val JA_ASSET = "translation/ja_zh_en_gloss.tsv"

    private data class Tables(
        val forward: Map<String, Entry>,
        val reverse: Map<String, String>,
        val japanese: Map<String, JaSense>,
    )

    private val tables = AtomicReference<Tables?>(null)

    @Synchronized
    fun ensureLoaded() {
        if (tables.get() != null) return
        tables.set(load())
    }

    fun entryOf(text: String): Entry? {
        val t = tables.get() ?: return null
        if (text.isBlank()) return null
        t.forward[text]?.let { return it }
        if (text.length > 1) {
            for (len in text.length - 1 downTo 1) {
                t.forward[text.substring(0, len)]?.let { return it }
            }
        }
        return null
    }

    fun glossOf(text: String): String? = entryOf(text)?.en

    fun japaneseSense(text: String): JaSense? {
        val t = tables.get() ?: return null
        if (text.isBlank()) return null
        t.japanese[text]?.let { return it }
        val hira = katakanaToHiragana(text)
        if (hira != text) t.japanese[hira]?.let { return it }
        return null
    }

    fun sourceOfEnglish(english: String): String? {
        val t = tables.get() ?: return null
        val key = english.trim().lowercase()
        if (key.isEmpty()) return null
        return t.reverse[key]
    }

    fun isLoaded(): Boolean = tables.get() != null

    internal fun replaceForTest(
        forward: Map<String, Entry>,
        reverse: Map<String, String>,
        japanese: Map<String, JaSense> = emptyMap(),
    ) {
        tables.set(Tables(forward, reverse, japanese))
    }

    internal fun clearForTest() {
        tables.set(null)
    }

    private fun load(): Tables {
        val forward = HashMap<String, Entry>(1024)
        val reverse = HashMap<String, String>(1024)
        val japanese = HashMap<String, JaSense>(1024)
        try {
            appContext.assets.open(ASSET).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.forEach { line ->
                    if (line.isBlank() || line.startsWith("#")) return@forEach
                    val cols = line.split('\t')
                    if (cols.size < 2) return@forEach
                    val src = cols[0].trim()
                    val en = cols[1].trim().ifEmpty { null }
                    val ja = cols.getOrNull(2)?.trim()?.ifEmpty { null }
                    if (src.isEmpty() || (en == null && ja == null)) return@forEach
                    forward.putIfAbsent(src, Entry(en, ja))
                    val firstEn = en?.split(';', ',')?.firstOrNull()?.trim()?.lowercase()
                    if (!firstEn.isNullOrEmpty() && firstEn[0] in 'a'..'z') {
                        reverse.putIfAbsent(firstEn, src)
                    }
                    if (ja != null) {
                        japanese.putIfAbsent(ja, JaSense(src, en))
                    }
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "failed to load translation gloss")
        }
        try {
            appContext.assets.open(JA_ASSET).bufferedReader(Charsets.UTF_8).useLines { lines ->
                lines.forEach { line ->
                    if (line.isBlank() || line.startsWith("#")) return@forEach
                    val cols = line.split('\t')
                    if (cols.size < 2) return@forEach
                    val ja = cols[0].trim()
                    val zh = cols[1].trim()
                    val en = cols.getOrNull(2)?.trim()?.ifEmpty { null }
                    if (ja.isEmpty() || zh.isEmpty()) return@forEach
                    japanese[ja] = JaSense(zh, en)
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "failed to load Japanese gloss")
        }
        Timber.i(
            "translation gloss loaded forward=%d reverse=%d japanese=%d",
            forward.size,
            reverse.size,
            japanese.size,
        )
        return Tables(forward, reverse, japanese)
    }

    internal fun katakanaToHiragana(text: String): String = buildString(text.length) {
        for (ch in text) {
            append(
                if (ch in '\u30A1'..'\u30F6') (ch.code - 0x60).toChar() else ch
            )
        }
    }
}
