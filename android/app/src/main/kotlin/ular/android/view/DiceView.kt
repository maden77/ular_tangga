package ular.android.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

/**
 * Dadu putih bergambar (pip hitam 1..6) digambar langsung di Canvas.
 * [value] 0 = belum ada dadu (tampilan kosong bernada lembut).
 */
class DiceView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    var value: Int = 0
        set(v) {
            field = v.coerceIn(0, 6)
            invalidate()
        }

    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFFFFFFF.toInt()
    }
    private val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFFC9B795.toInt()
    }
    private val pipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF33261A.toInt()
    }
    private val idlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFE7DAC2.toInt()
    }

    override fun onDraw(canvas: Canvas) {
        val s = width.toFloat().coerceAtLeast(height.toFloat())
        val pad = s * 0.10f
        val rect = RectF(pad, pad, s - pad, s - pad)
        val radius = s * 0.20f

        edgePaint.strokeWidth = s * 0.035f
        canvas.drawRoundRect(rect, radius, radius, facePaint)
        canvas.drawRoundRect(rect, radius, radius, edgePaint)

        val pipR = s * 0.078f
        if (value == 0) {
            // Belum dikocok: lima titik samar.
            idlePips().forEach { (fx, fy) ->
                canvas.drawCircle(
                    rect.left + fx * rect.width(),
                    rect.top + fy * rect.height(), pipR, idlePaint
                )
            }
        } else {
            pips(value).forEach { (fx, fy) ->
                canvas.drawCircle(
                    rect.left + fx * rect.width(),
                    rect.top + fy * rect.height(), pipR, pipPaint
                )
            }
        }
    }

    private fun pips(v: Int): List<Pair<Float, Float>> = when (v) {
        1 -> listOf(0.5f to 0.5f)
        2 -> listOf(0.28f to 0.28f, 0.72f to 0.72f)
        3 -> listOf(0.28f to 0.28f, 0.5f to 0.5f, 0.72f to 0.72f)
        4 -> listOf(
            0.28f to 0.28f, 0.72f to 0.28f,
            0.28f to 0.72f, 0.72f to 0.72f
        )
        5 -> listOf(
            0.28f to 0.28f, 0.72f to 0.28f, 0.5f to 0.5f,
            0.28f to 0.72f, 0.72f to 0.72f
        )
        else -> listOf(
            0.28f to 0.26f, 0.72f to 0.26f,
            0.28f to 0.5f, 0.72f to 0.5f,
            0.28f to 0.74f, 0.72f to 0.74f
        )
    }

    private fun idlePips(): List<Pair<Float, Float>> = listOf(
        0.28f to 0.28f, 0.72f to 0.28f, 0.5f to 0.5f,
        0.28f to 0.72f, 0.72f to 0.72f
    )
}
