/*
 * SPDX-License-Identifier: LGPL-2.1-or-later
 * SPDX-FileCopyrightText: Copyright 2026 TapFeet Contributors
 */
package org.fcitx.fcitx5.android.input.voice

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View

/**
 * 语音输入动效：替代工具栏麦克风按钮。
 *
 * - 录音中：没声音时静止；有声音时涟漪跟着音量张开；
 * - 识别中：转圈，表示正在收尾。
 */
class VoiceWaveView(context: Context) : View(context) {

    /** 目标音量 0..1；视图内部平滑到 [smoothedLevel]。 */
    var level: Float = 0f

    /** true = 识别中（波浪滚动）；false = 录音中（跟随音量）。 */
    var indeterminate: Boolean = false

    private var smoothedLevel = 0f
    private var startTime = 0L

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    fun setBarColor(color: Int) {
        paint.color = color
        invalidate()
    }

    /** 新的一次录音从静止开始，不接着上一次的音量和相位。 */
    fun reset() {
        level = 0f
        smoothedLevel = 0f
        startTime = 0L
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (startTime == 0L) startTime = System.currentTimeMillis()
        smoothedLevel += (level - smoothedLevel) * 0.25f
        val t = (System.currentTimeMillis() - startTime) / 1000f
        val cx = width / 2f
        val cy = height / 2f
        val base = minOf(width, height) / 2f
        if (indeterminate) {
            // 识别中：一道圆弧转圈，表示正在收尾。
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = base * 0.14f
            paint.alpha = 230
            val sweep = 78f
            val start = (t * 360f) % 360f
            canvas.drawArc(
                cx - base * 0.62f,
                cy - base * 0.62f,
                cx + base * 0.62f,
                cy + base * 0.62f,
                start,
                sweep,
                false,
                paint,
            )
            paint.alpha = 255
            paint.style = Paint.Style.FILL
        } else if (smoothedLevel < 0.04f && level < 0.04f) {
            // 没听到声音：静止，不假装在抖。
            paint.alpha = 200
            canvas.drawCircle(cx, cy, base * 0.26f, paint)
            paint.alpha = 255
        } else {
            // 录音中：涟漪半径和透明度跟着音量走。
            val amp = smoothedLevel.coerceIn(0f, 1f)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = base * 0.08f
            for (i in 0 until 2) {
                val phase = ((t * (0.9f + amp)) + i * 0.5f) % 1f
                paint.alpha = ((1f - phase) * amp * 220f).toInt().coerceIn(0, 255)
                val r = base * (0.22f + phase * (0.28f + 0.46f * amp))
                canvas.drawCircle(cx, cy, r, paint)
            }
            paint.style = Paint.Style.FILL
            paint.alpha = 255
            canvas.drawCircle(cx, cy, base * (0.22f + 0.28f * amp), paint)
        }
        if (visibility == VISIBLE) {
            postInvalidateOnAnimation()
        }
    }
}
