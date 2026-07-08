package com.example.attendanceapp.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

/** A minimal bar chart: pass in labels + values, it draws proportional bars. */
class BarChartView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var labels: List<String> = emptyList()
    private var values: List<Int> = emptyList()

    private val barPaint = Paint().apply { color = Color.parseColor("#1565C0") }
    private val textPaint = Paint().apply {
        color = Color.parseColor("#757575")
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }
    private val valuePaint = Paint().apply {
        color = Color.parseColor("#212121")
        textSize = 30f
        textAlign = Paint.Align.CENTER
    }

    fun setData(labels: List<String>, values: List<Int>) {
        this.labels = labels
        this.values = values
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.isEmpty()) return

        val maxValue = (values.maxOrNull() ?: 1).coerceAtLeast(1)
        val barCount = values.size
        val spacing = 16f
        val barWidth = (width - spacing * (barCount + 1)) / barCount
        val chartHeight = height - 60f

        for (i in values.indices) {
            val barHeight = (values[i].toFloat() / maxValue) * chartHeight
            val left = spacing + i * (barWidth + spacing)
            val top = chartHeight - barHeight
            val right = left + barWidth
            val bottom = chartHeight

            canvas.drawRect(left, top, right, bottom, barPaint)
            canvas.drawText(values[i].toString(), left + barWidth / 2, top - 8f, valuePaint)
            canvas.drawText(labels[i], left + barWidth / 2, height - 10f, textPaint)
        }
    }
}