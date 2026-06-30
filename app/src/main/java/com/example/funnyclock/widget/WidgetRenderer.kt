package com.example.funnyclock.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import com.example.funnyclock.clock.ClockAssetLoader
import com.example.funnyclock.clock.ClockDrawing
import com.example.funnyclock.clock.ClockStyles
import com.example.funnyclock.data.AppPrefs
import com.example.funnyclock.data.ImageLibrary
import java.util.Calendar

/**
 * Renders a widget's clock face into a [Bitmap] using the shared
 * [ClockDrawing]. The second hand is never drawn in the widget (it can't
 * animate and would just waste battery on minute updates).
 */
object WidgetRenderer {

    fun render(context: Context, widgetId: Int, sizePx: Int): Bitmap {
        val size = sizePx.coerceAtLeast(96)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val style = ClockStyles.byId(AppPrefs.getWidgetStyle(context, widgetId))
        val photo = ImageLibrary.load(context, AppPrefs.getWidgetImageId(context, widgetId))
        val assets = ClockAssetLoader.get(context, style)
        val calendar = Calendar.getInstance()

        ClockDrawing.draw(
            canvas = canvas,
            size = size.toFloat(),
            style = style,
            photo = photo,
            calendar = calendar,
            drawSeconds = false,
            assets = assets,
            darkenPhoto = AppPrefs.getDarkenImage(context)
        )
        return bitmap
    }
}
