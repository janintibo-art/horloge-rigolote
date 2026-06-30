package com.example.funnyclock.data

import android.content.Context

/**
 * Lightweight SharedPreferences wrapper for app + widget settings.
 *
 * Widget style/image fall back to the global app selection when a specific
 * widget instance has no value of its own.
 */
object AppPrefs {

    private const val PREFS = "funny_clock_prefs"

    private const val KEY_STYLE = "selected_style_id"
    private const val KEY_ACTIVE_IMAGE = "active_image_id"
    private const val KEY_DARKEN = "darken_image"
    private const val KEY_WIDGET_STYLE = "widget_style_"
    private const val KEY_WIDGET_IMAGE = "widget_image_id_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // --- Global app selection ----------------------------------------------

    fun getSelectedStyleId(context: Context): String =
        prefs(context).getString(KEY_STYLE, "classic") ?: "classic"

    fun setSelectedStyleId(context: Context, id: String) {
        prefs(context).edit().putString(KEY_STYLE, id).apply()
    }

    /** Id of the image currently shown by the app, or null for none. */
    fun getActiveImageId(context: Context): String? =
        prefs(context).getString(KEY_ACTIVE_IMAGE, null)

    fun setActiveImageId(context: Context, id: String?) {
        prefs(context).edit().putString(KEY_ACTIVE_IMAGE, id).apply()
    }

    /** Whether to draw a dark veil over the center image (helps hand visibility). */
    fun getDarkenImage(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DARKEN, true)

    fun setDarkenImage(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DARKEN, enabled).apply()
    }

    // --- Per-widget settings (with global fallback) ------------------------

    fun getWidgetStyle(context: Context, widgetId: Int): String {
        val specific = prefs(context).getString(KEY_WIDGET_STYLE + widgetId, null)
        return specific ?: getSelectedStyleId(context)
    }

    fun setWidgetStyle(context: Context, widgetId: Int, id: String) {
        prefs(context).edit().putString(KEY_WIDGET_STYLE + widgetId, id).apply()
    }

    /**
     * Image id for a widget. If the widget was configured with an explicit
     * choice it is honored (including the explicit "none" marker); otherwise
     * it falls back to the app's active image.
     */
    fun getWidgetImageId(context: Context, widgetId: Int): String? {
        val key = KEY_WIDGET_IMAGE + widgetId
        if (!prefs(context).contains(key)) return getActiveImageId(context)
        val value = prefs(context).getString(key, null)
        return value?.ifEmpty { null }
    }

    /** Pass null to mean "no image" (stored as an explicit marker). */
    fun setWidgetImageId(context: Context, widgetId: Int, id: String?) {
        prefs(context).edit().putString(KEY_WIDGET_IMAGE + widgetId, id ?: "").apply()
    }

    /** Removes any per-widget image choice that points at [imageId]. */
    fun clearWidgetImageReferences(context: Context, imageId: String) {
        val editor = prefs(context).edit()
        for ((key, value) in prefs(context).all) {
            if (key.startsWith(KEY_WIDGET_IMAGE) && value == imageId) {
                editor.remove(key)
            }
        }
        editor.apply()
    }

    fun removeWidget(context: Context, widgetId: Int) {
        prefs(context).edit()
            .remove(KEY_WIDGET_STYLE + widgetId)
            .remove(KEY_WIDGET_IMAGE + widgetId)
            .apply()
    }
}
