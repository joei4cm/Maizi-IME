/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

/**
 * 把 TinyASR 一次 push / finish 返回的事件收成当前预览。
 * commit 追加已确认的字；partial 替换还没说完的尾巴。
 * 内容没变时 TinyASR 不发 partial，所以没有新事件就沿用上一次的尾巴。
 */
object VoiceTinyAsrEvents {

    data class Snapshot(val committed: String = "", val partial: String = "") {
        val preview: String get() = join(committed, partial)
    }

    fun apply(previous: Snapshot, eventsJson: String?): Snapshot {
        if (eventsJson.isNullOrBlank()) return previous
        val events = runCatching { Json.parseToJsonElement(eventsJson) }.getOrNull() as? JsonArray
            ?: return previous
        var stable = previous.committed
        var partial = previous.partial
        for (element in events) {
            val event = element as? JsonObject ?: continue
            when ((event["type"] as? JsonPrimitive)?.contentOrNull) {
                "commit" -> {
                    stable = append(stable, event["words"] as? JsonArray)
                    partial = ""
                }
                "partial" -> {
                    partial = append(
                        append("", event["open"] as? JsonArray),
                        event["tail"] as? JsonArray,
                    )
                }
                "replace" -> {
                    stable = append("", event["words"] as? JsonArray)
                    partial = ""
                }
            }
        }
        return Snapshot(stable, partial)
    }

    private fun append(head: String, words: JsonArray?): String {
        if (words == null) return head
        var out = head
        for (item in words) {
            val word = item as? JsonObject ?: continue
            val text = (word["text"] as? JsonPrimitive)?.contentOrNull.orEmpty().trim()
            if (text.isEmpty()) continue
            val glued = (word["join"] as? JsonPrimitive)?.booleanOrNull == true
            out = if (glued) out + text else join(out, text)
        }
        return out
    }

    /** 中文之间直接相连；只有两边都是西文时才隔一个空格。 */
    private fun join(left: String, right: String): String {
        if (left.isEmpty()) return right
        if (right.isEmpty()) return left
        val l = left.last()
        val r = right.first()
        val continued = VoiceMixedText.continueAfter(left, right)
        if (continued.isEmpty()) return left
        if (continued != right) return left + continued
        val gap = l.code < 128 && r.code < 128 && r.isLetterOrDigit() &&
            (l.isLetterOrDigit() || l in ",.!?;:%")
        return if (gap) "$left $right" else left + right
    }
}
