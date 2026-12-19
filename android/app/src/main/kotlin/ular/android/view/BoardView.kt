package ular.android.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import ular.common.Board
import ular.engine.GameEngine
import kotlin.math.sin

/**
 * Papan Ular Tangga bergaya kartun (mengikuti foto referensi):
 *  - 10x10 sel warna pastel (merah, biru, kuning, hijau, putih) bernomor 1..100
 *    dengan pola belok-belok (boustrophedon): baris bawah kiri->kanan, bergantian.
 *  - Tangga kayu digambar dua rel + anak tangga.
 *  - Ular kartun bergelombang berkepala mata + lidah merah.
 *  - Token pemain sebagai lingkaran warna bernomor di tengah sel.
 *
 * Murni Canvas + framework Android (tanpa library UI eksternal).
 * Mesin game tetap di ular.engine; view hanya membaca [engine].
 */
class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    var engine: GameEngine? = null

    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFF4A3423.toInt()
    }
    private val boardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0xFFFFFCF2.toInt()
    }
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val cellStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xD9B98C.toInt()
        strokeWidth = 1.2f
    }
    private val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF33261A.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val railPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = 0xFF8D5A2B.toInt()
    }
    private val rungPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = 0xFFC6925E.toInt()
    }

    private val snakeBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val snakeHead = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val eyeWhite = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
    private val eyeBlack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF33261A.toInt() }
    private val tonguePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = 0xFFE5564B.toInt()
    }

    private val tokenRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = 0xFFFFFFFF.toInt()
    }
    private val tokenText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    /** Warna sel: putih, biru, kuning, merah, hijau (selang-seling ceria). */
    private val cellColors = intArrayOf(
        0xFFFFFFFF.toInt(),
        0xFFA9D6EC.toInt(),
        0xFFF7D774.toInt(),
        0xFFF49B8F.toInt(),
        0xFFA8D8A2.toInt()
    )

    /** Warna tubuh ular sesuai urutan di Board.snakes. */
    private val snakeColors = intArrayOf(
        0xFF4FA3D1.toInt(), // biru
        0xFFF2A93B.toInt(), // oranye
        0xFF7CB86B.toInt(), // hijau
        0xFFE2725B.toInt(), // merah
        0xFF9B7BC8.toInt(), // ungu
        0xFF5FB8A8.toInt(), // teal
        0xFFE58BB1.toInt(), // merah muda
        0xFFA9C85A.toInt(), // limau
        0xFFB07A4F.toInt(), // cokelat
        0xFF6FC7D9.toInt()  // cyan
    )

    companion object {
        val PLAYER_COLORS = intArrayOf(
            0xFFE53935.toInt(), // pemain 1 merah
            0xFF1E88E5.toInt(), // pemain 2 biru
            0xFF43A047.toInt(), // pemain 3 hijau
            0xFFFB8C00.toInt()  // pemain 4 oranye
        )
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = MeasureSpec.getSize(widthMeasureSpec)
        val h = MeasureSpec.getSize(heightMeasureSpec)
        val size = when {
            w > 0 && h > 0 -> minOf(w, h)
            w > 0 -> w
            else -> h
        }
        setMeasuredDimension(size, size)
    }

    override fun onDraw(canvas: Canvas) {
        val e = engine ?: return
        val board: Board = e.board

        val pad = paddingLeft.coerceAtLeast(paddingTop).coerceAtLeast(
            resources.displayMetrics.density.toInt() * 3
        )
        val inner = (width - pad * 2).toFloat()
        val ox = pad.toFloat()
        val oy = pad.toFloat()
        val cell = inner / 10f

        // Bingkai cokelat tebal seperti papan fisik.
        canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(),
            cell * 0.35f, cell * 0.35f, framePaint)
        canvas.drawRoundRect(ox - cell * 0.08f, oy - cell * 0.08f,
            ox + inner + cell * 0.08f, oy + inner + cell * 0.08f,
            cell * 0.22f, cell * 0.22f, boardPaint)

        // Sel 10x10 + nomor.
        for (r in 0 until 10) {
            for (c in 0 until 10) {
                val num = numberAt(r, c)
                val x0 = ox + c * cell
                val y0 = oy + r * cell
                val rect = RectF(x0 + 1f, y0 + 1f, x0 + cell - 1f, y0 + cell - 1f)
                cellPaint.color = cellColors[(r * 3 + c) % cellColors.size]
                canvas.drawRect(rect, cellPaint)
                canvas.drawRect(rect, cellStroke)

                numPaint.textSize = cell * 0.24f
                val baseline = y0 + cell * 0.68f
                canvas.drawText(num.toString(), x0 + cell / 2f, baseline, numPaint)
            }
        }

        drawLadders(canvas, board, ox, oy, cell)
        drawSnakes(canvas, board, ox, oy, cell)
        drawTokens(canvas, e, ox, oy, cell)
    }

    /** Nomor sel pada baris r (0=atas), kolom c (0=kiri); pola belok-belok. */
    private fun numberAt(r: Int, c: Int): Int {
        val band = 9 - r
        return if (band % 2 == 0) band * 10 + (c + 1)
        else band * 10 + (10 - c)
    }

    private fun center(num: Int, ox: Float, oy: Float, cell: Float): PointF {
        val band = (num - 1) / 10
        val idx = (num - 1) % 10
        val c = if (band % 2 == 0) idx else 9 - idx
        val r = 9 - band
        return PointF(ox + (c + 0.5f) * cell, oy + (r + 0.5f) * cell)
    }

    private fun drawLadders(canvas: Canvas, board: Board, ox: Float, oy: Float, cell: Float) {
        val halfW = cell * 0.13f
        board.ladders.forEach { (foot, top) ->
            val a = center(foot, ox, oy, cell)
            val b = center(top, ox, oy, cell)
            val dx = b.x - a.x
            val dy = b.y - a.y
            val len = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len

            railPaint.strokeWidth = cell * 0.10f
            canvas.drawLine(a.x + nx * halfW, a.y + ny * halfW,
                b.x + nx * halfW, b.y + ny * halfW, railPaint)
            canvas.drawLine(a.x - nx * halfW, a.y - ny * halfW,
                b.x - nx * halfW, b.y - ny * halfW, railPaint)

            rungPaint.strokeWidth = cell * 0.07f
            var t = 0.14f
            while (t < 0.97f) {
                val qx = a.x + dx * t
                val qy = a.y + dy * t
                canvas.drawLine(qx + nx * halfW * 0.95f, qy + ny * halfW * 0.95f,
                    qx - nx * halfW * 0.95f, qy - ny * halfW * 0.95f, rungPaint)
                t += 0.145f
            }
        }
    }

    private fun drawSnakes(canvas: Canvas, board: Board, ox: Float, oy: Float, cell: Float) {
        board.snakes.entries.forEachIndexed { index, entry ->
            val headNum = entry.key     // kepala (nomor besar, di atas)
            val tailNum = entry.value   // ekor (nomor kecil, di bawah)
            val head = center(headNum, ox, oy, cell)
            val tail = center(tailNum, ox, oy, cell)
            val color = snakeColors[index % snakeColors.size]

            // Titik-titik gelombang dari ekor ke kepala.
            val dx = head.x - tail.x
            val dy = head.y - tail.y
            val len = Math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
            val nx = -dy / len
            val ny = dx / len
            val pts = ArrayList<PointF>(9)
            for (k in 0..8) {
                val t = k / 8f
                val wave = sin(t * Math.PI * 2.4).toFloat() * cell * 0.26f
                pts.add(PointF(tail.x + dx * t + nx * wave, tail.y + dy * t + ny * wave))
            }

            snakeBody.color = color
            snakeBody.strokeWidth = cell * 0.15f
            val path = Path()
            path.moveTo(pts[0].x, pts[0].y)
            for (k in 1 until pts.size - 1) {
                val mx = (pts[k].x + pts[k + 1].x) / 2f
                val my = (pts[k].y + pts[k + 1].y) / 2f
                path.quadTo(pts[k].x, pts[k].y, mx, my)
            }
            path.lineTo(pts.last().x, pts.last().y)
            canvas.drawPath(path, snakeBody)

            // Kepala bulat + mata + lidah.
            val headR = cell * 0.23f
            snakeHead.color = color
            canvas.drawCircle(head.x, head.y, headR, snakeHead)

            // Arah hadap kepala menuju titik sebelumnya (ke bawah/ekor).
            val prev = pts[pts.size - 2]
            val vx = head.x - prev.x
            val vy = head.y - prev.y
            val vl = Math.hypot(vx.toDouble(), vy.toDouble()).toFloat().coerceAtLeast(1f)
            val ux = vx / vl
            val uy = vy / vl
            val pnx = -uy
            val pny = ux

            val eyeR = cell * 0.055f
            val pupilR = cell * 0.028f
            for (side in floatArrayOf(-1f, 1f)) {
                val ex = head.x + pnx * side * cell * 0.075f - ux * cell * 0.05f
                val ey = head.y + pny * side * cell * 0.075f - uy * cell * 0.05f
                canvas.drawCircle(ex, ey, eyeR, eyeWhite)
                canvas.drawCircle(ex - ux * cell * 0.018f, ey - uy * cell * 0.018f, pupilR, eyeBlack)
            }

            tonguePaint.strokeWidth = cell * 0.035f
            val tx = head.x + ux * headR
            val ty = head.y + uy * headR
            val fork = cell * 0.07f
            canvas.drawLine(tx, ty, tx + ux * fork, ty + uy * fork, tonguePaint)
            canvas.drawLine(tx + ux * fork, ty + uy * fork,
                tx + ux * fork * 1.5f + pnx * fork * 0.5f,
                ty + uy * fork * 1.5f + pny * fork * 0.5f, tonguePaint)
            canvas.drawLine(tx + ux * fork, ty + uy * fork,
                tx + ux * fork * 1.5f - pnx * fork * 0.5f,
                ty + uy * fork * 1.5f - pny * fork * 0.5f, tonguePaint)
        }
    }

    private fun drawTokens(canvas: Canvas, e: GameEngine, ox: Float, oy: Float, cell: Float) {
        val byPos = HashMap<Int, MutableList<Int>>()
        e.players.forEachIndexed { i, p ->
            if (p.position > 0) byPos.getOrPut(p.position) { mutableListOf() }.add(i)
        }
        val slots = arrayOf(
            floatArrayOf(0f, 0f),
            floatArrayOf(-0.20f, -0.20f),
            floatArrayOf(0.20f, -0.20f),
            floatArrayOf(0f, 0.22f)
        )
        val tokenR = cell * 0.21f
        byPos.forEach { (num, players) ->
            val center = center(num, ox, oy, cell)
            players.forEachIndexed { slot, pi ->
                val off = slots[slot % slots.size]
                val cx = center.x + off[0] * cell
                val cy = center.y + off[1] * cell
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = PLAYER_COLORS[pi % PLAYER_COLORS.size]
                }
                canvas.drawCircle(cx, cy, tokenR, paint)
                tokenRing.strokeWidth = cell * 0.045f
                canvas.drawCircle(cx, cy, tokenR, tokenRing)
                tokenText.textSize = cell * 0.20f
                canvas.drawText((pi + 1).toString(), cx, cy + cell * 0.075f, tokenText)
            }
        }
    }
}
