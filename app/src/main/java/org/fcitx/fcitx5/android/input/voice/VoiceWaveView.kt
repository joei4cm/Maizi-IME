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
 * - 录音中：圆随音量呼吸，外圈光晕跟着音量张开；
 * - 识别中：两道圆环向外扩，表示还在改写。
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
            // 识别中：两道错开的圆环向外扩，表示还在改写。
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = base * 0.12f
            for (i in 0 until 2) {
                val phase = ((t * 1.4f) + i * 0.5f) % 1f
                paint.alpha = ((1f - phase) * 220).toInt().coerceIn(0, 255)
                val r = base * (0.28f + 0.62f * phase)
                canvas.drawCircle(cx, cy, r, paint)
            }
            paint.alpha = 255
            paint.style = Paint.Style.FILL
        } else {
            // 录音中：圆随音量呼吸，外圈光晕跟着音量张开。
            val pulse = 0.34f + 0.42f * smoothedLevel
            paint.alpha = 70
            canvas.drawCircle(cx, cy, base * (0.42f + 0.5f * smoothedLevel), paint)
            paint.alpha = 255
            canvas.drawCircle(cx, cy, base * pulse, paint)
        }
        if (visibility == VISIBLE) {
            postInvalidateOnAnimation()
        }
    }
}
