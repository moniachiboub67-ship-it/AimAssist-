package com.aimassistpro

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

class CrosshairView(context: Context) : View(context) {
    var color: Int = 0xFF00FF00.toInt(); set(v) { field = v; invalidate() }
    var shape: String = "cross"; set(v) { field = v; invalidate() }
    var stroke: Float = 3f; set(v) { field = v; invalidate() }
    var alphaValue: Float = 1f; set(v) { field = v.coerceIn(0f, 1f); invalidate() }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f; val cy = height / 2f; val r = (width.coerceAtMost(height) * .23f)
        paint.color = color; paint.alpha = (255 * alphaValue).toInt(); paint.strokeWidth = stroke
        when (shape) {
            "dot" -> { paint.style = Paint.Style.FILL; canvas.drawCircle(cx, cy, stroke * 1.5f, paint); paint.style = Paint.Style.STROKE }
            "circle" -> { canvas.drawCircle(cx, cy, r * .62f, paint); canvas.drawCircle(cx, cy, stroke, paint) }
            "x" -> { canvas.drawLine(cx-r, cy-r, cx+r, cy+r, paint); canvas.drawLine(cx+r, cy-r, cx-r, cy+r, paint) }
            else -> { canvas.drawLine(cx-r, cy, cx-r*.25f, cy, paint); canvas.drawLine(cx+r*.25f, cy, cx+r, cy, paint); canvas.drawLine(cx, cy-r, cx, cy-r*.25f, paint); canvas.drawLine(cx, cy+r*.25f, cx, cy+r, paint) }
        }
    }
}
