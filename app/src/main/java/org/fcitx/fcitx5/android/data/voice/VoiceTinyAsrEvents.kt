/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * 把 TinyASR 一次 push / finish 返回的事件收成当前预览。
 * commit 追加已确认的字；partial 只替换还没说完的尾巴。
 */
object VoiceTinyAsrEvents {

    private val json = Json { ignoreUnknownKeys = true }

    data class Snapshot(val committed: String, val partial: String) {
        val preview: String get() = join(committed, partial)
    }

    fun apply(committed: String, eventsJson: String?): Snapshot {
        if (eventsJson.isNullOrBlank()) return Snapshot(committed, "")
        val events = runCatching { json.parseToJsonElement(eventsJson).jsonArray }.getOrNull()
            ?: return Snapshot(committed, "")
        var stable = committed
        var partial = ""
        for (element in events) {
            val event = element as? JsonObject ?: continue
            when (event["type"]?.jsonPrimitive?.contentOrNull) {
                "commit" -> {
                    stable = join(stable, words(event["words"] as? JsonArray))
                    partial = ""
                }
                "partial" -> {
                    partial = join(
                        words(event["open"] as? JsonArray),
                        words(event["tail"] as? JsonArray),
                    )
                }
                "replace" -> {
                    stable = words(event["words"] as? JsonArray)
                    partial = ""
                }
            }
        }
        return Snapshot(stable, partial)
    }

    internal fun join(left: String, right: String): String {
        if (left.isEmpty()) return right
        if (right.isEmpty()) return left
        val gap = needsSpace(left.last(), right.first())
        return if (gap) "$left $right" else left + right
    }

    private fun words(array: JsonArray?): String {
        if (array == null) return ""
        val out = StringBuilder()
        for (item in array) {
            val text = when (item) {
                is JsonObject -> item["text"]?.jsonPrimitive?.contentOrNull.orEmpty()
                else -> item.jsonPrimitive.contentOrNull.orEmpty()
            }.trim()
            if (text.isEmpty()) continue
            if (out.isNotEmpty() && needsSpace(out.last(), text.first())) out.append(' ')
            out.append(text)
        }
        return out.toString()
    }

    private fun needsSpace(left: Char, right: Char): Boolean {
        return left.isLetterOrDigit() && right.isLetterOrDigit() &&
            left.code < 128 && right.code < 128
    }
}
