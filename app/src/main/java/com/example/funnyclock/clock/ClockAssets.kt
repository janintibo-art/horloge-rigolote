package com.example.funnyclock.clock

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * Decoded bitmaps for a given style. Any field may be null when the style
 * relies on procedural drawing for that element.
 */
data class ClockAssets(
    val frame: Bitmap? = null,
    val hour: Bitmap? = null,
    val minute: Bitmap? = null,
    val second: Bitmap? = null
)

/**
 * Loads and caches the drawable bitmaps used by a [ClockStyle].
 * Vector drawables cannot be decoded with decodeResource and will simply
 * return null here, in which case the renderer falls back to procedural draw.
 */
object ClockAssetLoader {

    private val cache = HashMap<String, ClockAssets>()

    fun get(context: Context, style: ClockStyle): ClockAssets {
        cache[style.id]?.let { return it }

        val assets = ClockAssets(
            frame = decode(context, style.frameRes),
            hour = decode(context, style.hourHandRes),
            minute = decode(context, style.minuteHandRes),
            second = decode(context, style.secondHandRes)
        )
        cache[style.id] = assets
        return assets
    }

    fun clear() = cache.clear()

    private fun decode(context: Context, resId: Int): Bitmap? {
        if (resId == 0) return null
        return try {
            BitmapFactory.decodeResource(context.resources, resId)
        } catch (e: Exception) {
            null
        }
    }
}
