package com.example.funnyclock.clock

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Context-free clock renderer shared by the on-screen [ClockView] and the
 * home-screen widget. Everything is drawn into a square area of the given
 * [size]; the caller is responsible for centering / translating the canvas.
 */
object ClockDrawing {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    /**
     * @param size      width == height of the drawing area, in pixels
     * @param style     colors + image references
     * @param photo     optional centered face photo (already square-ish)
     * @param calendar  the time to render
     * @param drawSeconds whether to draw the second hand
     * @param assets    decoded images for [style] (may contain nulls)
     */
    fun draw(
        canvas: Canvas,
        size: Float,
        style: ClockStyle,
        photo: Bitmap?,
        calendar: Calendar,
        drawSeconds: Boolean,
        assets: ClockAssets,
        darkenPhoto: Boolean = true
    ) {
        val cx = size / 2f
        val cy = size / 2f
        val radius = size / 2f * 0.96f

        // --- Face background ------------------------------------------------
        if (photo != null) {
            drawPhotoCircle(canvas, cx, cy, radius * 0.98f, photo)
            if (darkenPhoto) {
                // subtle dark veil so the hands stay readable over any photo
                paint.style = Paint.Style.FILL
                paint.color = 0x22000000
                canvas.drawCircle(cx, cy, radius * 0.98f, paint)
            }
        } else {
            paint.style = Paint.Style.FILL
            paint.color = style.faceColor
            canvas.drawCircle(cx, cy, radius, paint)
        }

        // --- Frame / rim ----------------------------------------------------
        val frame = assets.frame
        if (frame != null) {
            val dst = Rect(0, 0, size.toInt(), size.toInt())
            canvas.drawBitmap(frame, null, dst, bitmapPaint)
        } else {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = size * 0.035f
            paint.color = style.rimColor
            canvas.drawCircle(cx, cy, radius, paint)

            drawTicks(canvas, cx, cy, radius, style)
            if (style.showNumbers) {
                drawNumbers(canvas, cx, cy, radius, size, style)
            }
        }

        // --- Hands ----------------------------------------------------------
        val hours = calendar.get(Calendar.HOUR)
        val minutes = calendar.get(Calendar.MINUTE)
        val seconds = calendar.get(Calendar.SECOND)

        val hourAngle = (hours + minutes / 60f) * 30f
        val minuteAngle = (minutes + seconds / 60f) * 6f
        val secondAngle = seconds * 6f

        // hour hand
        if (assets.hour != null) {
            drawHandBitmap(canvas, cx, cy, size, hourAngle, assets.hour)
        } else {
            drawHand(canvas, cx, cy, hourAngle, radius * 0.5f, size * 0.022f,
                style.hourHandColor, radius * 0.12f)
        }

        // minute hand
        if (assets.minute != null) {
            drawHandBitmap(canvas, cx, cy, size, minuteAngle, assets.minute)
        } else {
            drawHand(canvas, cx, cy, minuteAngle, radius * 0.78f, size * 0.016f,
                style.minuteHandColor, radius * 0.12f)
        }

        // second hand
        if (drawSeconds) {
            if (assets.second != null) {
                drawHandBitmap(canvas, cx, cy, size, secondAngle, assets.second)
            } else {
                drawHand(canvas, cx, cy, secondAngle, radius * 0.86f, size * 0.008f,
                    style.secondHandColor, radius * 0.18f)
            }
        }

        // --- Center cap -----------------------------------------------------
        paint.style = Paint.Style.FILL
        paint.color = if (drawSeconds) style.secondHandColor else style.hourHandColor
        canvas.drawCircle(cx, cy, size * 0.022f, paint)
        paint.color = Color.WHITE
        canvas.drawCircle(cx, cy, size * 0.010f, paint)
    }

    private fun drawPhotoCircle(
        canvas: Canvas, cx: Float, cy: Float, r: Float, photo: Bitmap
    ) {
        val src = min(photo.width, photo.height).toFloat()
        val scale = (r * 2f) / src
        val matrix = Matrix()
        // center-crop the photo into the circle
        matrix.postTranslate(-(photo.width - src) / 2f, -(photo.height - src) / 2f)
        matrix.postScale(scale, scale)
        matrix.postTranslate(cx - r, cy - r)

        val shader = BitmapShader(photo, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        shader.setLocalMatrix(matrix)
        paint.style = Paint.Style.FILL
        paint.shader = shader
        canvas.drawCircle(cx, cy, r, paint)
        paint.shader = null
    }

    private fun drawTicks(
        canvas: Canvas, cx: Float, cy: Float, radius: Float, style: ClockStyle
    ) {
        paint.style = Paint.Style.STROKE
        paint.color = style.tickColor
        for (i in 0 until 60) {
            val angle = Math.toRadians((i * 6).toDouble())
            val isHour = i % 5 == 0
            val inner = radius * if (isHour) 0.82f else 0.88f
            paint.strokeWidth = radius * if (isHour) 0.022f else 0.010f
            val sx = cx + (inner * sin(angle)).toFloat()
            val sy = cy - (inner * cos(angle)).toFloat()
            val ex = cx + (radius * 0.92f * sin(angle)).toFloat()
            val ey = cy - (radius * 0.92f * cos(angle)).toFloat()
            canvas.drawLine(sx, sy, ex, ey, paint)
        }
    }

    private fun drawNumbers(
        canvas: Canvas, cx: Float, cy: Float, radius: Float, size: Float, style: ClockStyle
    ) {
        textPaint.color = style.tickColor
        textPaint.textSize = size * 0.10f
        textPaint.isFakeBoldText = true
        val textRadius = radius * 0.68f
        for (n in 1..12) {
            val angle = Math.toRadians((n * 30).toDouble())
            val x = cx + (textRadius * sin(angle)).toFloat()
            val y = cy - (textRadius * cos(angle)).toFloat()
            // vertically center the text on its baseline
            val yOffset = (textPaint.descent() + textPaint.ascent()) / 2f
            canvas.drawText(n.toString(), x, y - yOffset, textPaint)
        }
    }

    private fun drawHand(
        canvas: Canvas, cx: Float, cy: Float, angleDeg: Float,
        length: Float, width: Float, color: Int, tailLength: Float
    ) {
        canvas.save()
        canvas.rotate(angleDeg, cx, cy)
        paint.style = Paint.Style.FILL
        paint.color = color
        paint.strokeWidth = width
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(cx, cy + tailLength, cx, cy - length, paint)
        canvas.restore()
    }

    /**
     * Draws a hand image. The PNG must point UP (12 o'clock) and be centered
     * on the pivot; its height is scaled to the clock diameter.
     */
    private fun drawHandBitmap(
        canvas: Canvas, cx: Float, cy: Float, size: Float, angleDeg: Float, hand: Bitmap
    ) {
        val targetHeight = size
        val scale = targetHeight / hand.height
        val w = hand.width * scale
        val h = hand.height * scale

        canvas.save()
        canvas.rotate(angleDeg, cx, cy)
        val matrix = Matrix()
        matrix.postScale(scale, scale)
        matrix.postTranslate(cx - w / 2f, cy - h / 2f)
        canvas.drawBitmap(hand, matrix, bitmapPaint)
        canvas.restore()
    }
}
