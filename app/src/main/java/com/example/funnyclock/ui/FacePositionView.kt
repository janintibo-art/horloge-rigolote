package com.example.funnyclock.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.net.Uri
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import kotlin.math.min

/**
 * Lets the user pan & pinch a photo behind a circular mask so they can place
 * a face exactly in the middle. [exportCircleBitmap] returns the square crop.
 */
class FacePositionView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var sourceBitmap: Bitmap? = null
    private val matrix = Matrix()

    /** Called whenever the user finishes panning/zooming (or the image changes). */
    var onAdjusted: (() -> Unit)? = null

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xAA000000.toInt() }
    private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.WHITE
        strokeWidth = 6f
    }

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                matrix.postScale(
                    detector.scaleFactor, detector.scaleFactor,
                    detector.focusX, detector.focusY
                )
                invalidate()
                return true
            }
        })

    private var lastX = 0f
    private var lastY = 0f

    private fun circleRadius(): Float = min(width, height) * 0.42f

    fun setImageUri(uri: Uri) {
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(input, null, opts)
                var sample = 1
                val maxDim = 2048
                while (opts.outWidth / sample > maxDim || opts.outHeight / sample > maxDim) {
                    sample *= 2
                }
                context.contentResolver.openInputStream(uri)?.use { input2 ->
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    sourceBitmap = BitmapFactory.decodeStream(input2, null, decodeOpts)
                }
            }
            resetMatrix()
            invalidate()
            onAdjusted?.invoke()
        } catch (e: Exception) {
            // ignore decode errors
        }
    }

    fun setImageBitmap(bitmap: Bitmap?) {
        sourceBitmap = bitmap
        resetMatrix()
        invalidate()
        onAdjusted?.invoke()
    }

    fun hasImage(): Boolean = sourceBitmap != null

    private fun resetMatrix() {
        val bmp = sourceBitmap ?: return
        if (width == 0 || height == 0) return
        matrix.reset()
        // scale so the photo covers the circle, then center it
        val diameter = circleRadius() * 2f
        val scale = diameter / min(bmp.width, bmp.height)
        matrix.postScale(scale, scale)
        val dx = width / 2f - bmp.width * scale / 2f
        val dy = height / 2f - bmp.height * scale / 2f
        matrix.postTranslate(dx, dy)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (sourceBitmap != null) {
            resetMatrix()
            onAdjusted?.invoke()
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastX = event.x
                lastY = event.y
            }
            MotionEvent.ACTION_MOVE -> {
                if (!scaleDetector.isInProgress) {
                    val dx = event.x - lastX
                    val dy = event.y - lastY
                    matrix.postTranslate(dx, dy)
                    invalidate()
                }
                lastX = event.x
                lastY = event.y
            }
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP,
            MotionEvent.ACTION_CANCEL -> {
                onAdjusted?.invoke()
            }
        }
        return true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.parseColor("#111111"))
        val bmp = sourceBitmap
        if (bmp != null) {
            canvas.drawBitmap(bmp, matrix, bitmapPaint)
        }
        // dim everything, then punch a transparent circle in the middle
        val saved = canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), null)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimPaint)
        canvas.drawCircle(width / 2f, height / 2f, circleRadius(), clearPaint)
        canvas.restoreToCount(saved)
        canvas.drawCircle(width / 2f, height / 2f, circleRadius(), ringPaint)
    }

    /**
     * Renders the content currently inside the circle into a square bitmap of
     * [outSize] x [outSize] pixels.
     */
    fun exportCircleBitmap(outSize: Int): Bitmap? {
        val bmp = sourceBitmap ?: return null
        val r = circleRadius()
        val vcx = width / 2f
        val vcy = height / 2f

        val export = Matrix(matrix)
        // move the circle's top-left corner to the origin
        export.postTranslate(-(vcx - r), -(vcy - r))
        // scale the circle's bounding box up to the requested output size
        val scale = outSize / (2f * r)
        export.postScale(scale, scale)

        val output = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawBitmap(bmp, export, bitmapPaint)
        return output
    }
}
