/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.data.voice

/**
 * 根据光标前最后一个词预测下一词。表是常见搭配，不是完整语言模型；
 * 没命中时退回高频虚词，避免候选栏空白。
 */
object VoiceNextWord {

    private val byTail = mapOf(
        "我" to listOf("们", "的", "是", "在", "想", "要"),
        "你" to listOf("好", "们", "的", "是", "看"),
        "他" to listOf("们", "的", "是", "说"),
        "她" to listOf("们", "的", "是", "说"),
        "我们" to listOf("的", "可以", "一起", "现在"),
        "你们" to listOf("的", "可以", "好"),
        "今天" to listOf("的", "天气", "晚上", "下午"),
        "明天" to listOf("的", "早上", "见", "上午"),
        "现在" to listOf("的", "可以", "开始", "就"),
        "可以" to listOf("的", "吗", "了", "一起"),
        "没有" to listOf("问题", "了", "关系", "啊"),
        "什么" to listOf("时候", "意思", "地方", "事"),
        "怎么" to listOf("样", "办", "了", "回事"),
        "因为" to listOf("我", "这", "所以"),
        "所以" to listOf("我", "就", "说"),
        "但是" to listOf("我", "还", "现在"),
        "如果" to listOf("你", "可以", "有"),
        "已经" to listOf("是", "到", "很"),
        "还是" to listOf("要", "可以", "不"),
        "这个" to listOf("是", "问题", "可以"),
        "那个" to listOf("是", "人", "时候"),
        "一下" to listOf("吧", "子", "儿"),
        "谢谢" to listOf("你", "大家", "了"),
        "你好" to listOf("吗", "啊", "呀"),
        "是" to listOf("的", "不", "一", "我"),
        "的" to listOf("话", "时候", "人", "东西"),
        "了" to listOf("吗", "吧", "啊", "一下"),
        "在" to listOf("这", "哪", "家", "做"),
        "有" to listOf("的", "没有", "点", "什么"),
        "不" to listOf("是", "要", "会", "行"),
        "很" to listOf("好", "多", "高兴", "不错"),
        "好" to listOf("的", "像", "了", "吧"),
        "the" to listOf("same", "first", "next", "other"),
        "to" to listOf("the", "be", "do", "go"),
        "i" to listOf("am", "think", "want", "will"),
        "you" to listOf("can", "are", "want", "know"),
    )

    private val fallbackZh = listOf("的", "了", "是", "我", "在", "有")
    private val fallbackEn = listOf("the", "to", "and", "a", "of")

    fun predict(context: String, limit: Int = 6): List<String> {
        val tail = tailToken(context) ?: return emptyList()
        val hit = byTail[tail] ?: byTail[tail.lowercase()]
        val words = hit ?: if (tail.any { it.code > 0x7f }) fallbackZh else fallbackEn
        return words.distinct().take(limit)
    }

    /** 取末尾一个中文词（最多 2 字）或一个英文单词。 */
    fun tailToken(context: String): String? {
        val text = context.trimEnd()
        if (text.isEmpty()) return null
        val last = text.last()
        if (last in 'A'..'Z' || last in 'a'..'z') {
            var i = text.length - 1
            while (i > 0 && (text[i - 1] in 'A'..'Z' || text[i - 1] in 'a'..'z')) i--
            return text.substring(i).lowercase()
        }
        if (last.code < 0x4e00) return null
        if (text.length >= 2) {
            val two = text.takeLast(2)
            if (two.all { it.code >= 0x4e00 } && byTail.containsKey(two)) return two
        }
        return last.toString()
    }
}
