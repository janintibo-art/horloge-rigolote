package com.example.funnyclock.clock

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import java.util.Calendar
import kotlin.math.min

/**
 * Live clock view drawn with [ClockDrawing]. Set [style], [photo] and
 * [showSeconds]; it ticks itself while attached to the window.
 */
class ClockView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    var style: ClockStyle = ClockStyles.default
        set(value) {
            field = value
            invalidate()
        }

    var photo: Bitmap? = null
        set(value) {
            field = value
            invalidate()
        }

    var showSeconds: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    var darkenPhoto: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    private val calendar: Calendar = Calendar.getInstance()

    private val ticker = object : Runnable {
        override fun run() {
            calendar.timeInMillis = System.currentTimeMillis()
            invalidate()
            // ~60fps when seconds are shown, otherwise a gentle refresh
            postOnAnimationDelayed(this, if (showSeconds) 16L else 1000L)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(ticker)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        removeCallbacks(ticker)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = min(width, height).toFloat()
        val dx = (width - size) / 2f
        val dy = (height - size) / 2f
        canvas.save()
        canvas.translate(dx, dy)
        val assets = ClockAssetLoader.get(context, style)
        calendar.timeInMillis = System.currentTimeMillis()
        ClockDrawing.draw(canvas, size, style, photo, calendar, showSeconds, assets, darkenPhoto)
        canvas.restore()
    }
}
