package com.example.finalwhistle

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class PitchView(c: Context?) : View(c) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var ball = 0f
    private var keeper = 0f
    private var target = 1
    private var dive = 1
    fun prepare(t: Int, d: Int) {
        target = t
        dive = d
        keeper = 0f
        ball = keeper
        invalidate()
    }

    fun setBall(v: Float) {
        ball = v
        invalidate()
    }

    fun setKeeper(v: Float) {
        keeper = v
        invalidate()
    }

    private fun color(c: Int) {
        p.setColor(c)
        p.setStyle(Paint.Style.FILL)
    }

    private fun line(c: Canvas, x: Float, y: Float, xx: Float, yy: Float, col: Int, width: Float) {
        color(col)
        p.setStrokeWidth(width)
        p.setStrokeCap(Paint.Cap.ROUND)
        c.drawLine(x, y, xx, yy, p)
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        c.save()
        c.scale(getWidth() / 360f, getHeight() / 260f)
        for (i in 0..7) {
            color(if (i % 2 == 0) -0xcb83b6 else -0xc679b0)
            c.drawRect(0f, i * 32.5f, 360f, (i + 1) * 32.5f, p)
        }
        val white = -0x150a17
        for (i in 0..10) line(
            c,
            (40 + i * 28).toFloat(),
            25f,
            (40 + i * 28).toFloat(),
            125f,
            -0x724b65,
            1f
        )
        for (i in 0..5) line(
            c,
            40f,
            (25 + i * 20).toFloat(),
            320f,
            (25 + i * 20).toFloat(),
            -0x724b65,
            1f
        )
        line(c, 40f, 125f, 40f, 25f, white, 5f)
        line(c, 40f, 25f, 320f, 25f, white, 5f)
        line(c, 320f, 25f, 320f, 125f, white, 5f)
        line(c, 25f, 130f, 335f, 130f, white, 2f)
        line(c, 25f, 130f, 10f, 185f, white, 2f)
        line(c, 335f, 130f, 350f, 185f, white, 2f)
        line(c, 10f, 185f, 350f, 185f, white, 2f)
        val k = 180 + (dive - 1) * 95 * keeper
        color(-0x3a72a0)
        c.drawCircle(k, 68f, 10f, p)
        line(c, k, 83f, k, 112f, -0x1040b5, 17f)
        line(c, k - 25, 88f, k + 25, 88f, -0x1040b5, 9f)
        line(c, k, 110f, k - 15, 133f, -0xebd8cb, 9f)
        line(c, k, 110f, k + 15, 133f, -0xebd8cb, 9f)
        val x = 180 + (target - 1) * 95 * ball
        val y = 226 - 132 * ball
        val r = 13 - 5 * ball
        color(Color.WHITE)
        c.drawCircle(x, y, r, p)
        color(-0xebd8cb)
        val pent = Path()
        for (i in 0..4) {
            val a = -Math.PI / 2 + i * 2 * Math.PI / 5
            val px = x + cos(a).toFloat() * r * .65f
            val py = y + sin(a).toFloat() * r * .65f
            if (i == 0) pent.moveTo(px, py) else pent.lineTo(px, py)
        }
        pent.close()
        c.drawPath(pent, p)
        c.restore()
    }
}
