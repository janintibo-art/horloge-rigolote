package com.example.funnyclock.data

import android.content.Context
import android.graphics.Bitmap
import org.json.JSONArray
import org.json.JSONObject

/** One saved center image: a stable id and a user-facing name. */
data class SavedImage(val id: String, val name: String)

/**
 * Stores a small library of center images. The bitmaps live in internal
 * storage (via [FaceStore]); this object keeps the index (id + name) and the
 * "active" selection in SharedPreferences.
 */
object ImageLibrary {

    private const val PREFS = "funny_clock_images"
    private const val KEY_INDEX = "index"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun all(context: Context): List<SavedImage> {
        val raw = prefs(context).getString(KEY_INDEX, null) ?: return emptyList()
        val list = mutableListOf<SavedImage>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(SavedImage(o.getString("id"), o.optString("name", "")))
            }
        } catch (e: Exception) {
            // ignore malformed index
        }
        return list
    }

    private fun saveIndex(context: Context, images: List<SavedImage>) {
        val arr = JSONArray()
        images.forEach { arr.put(JSONObject().put("id", it.id).put("name", it.name)) }
        prefs(context).edit().putString(KEY_INDEX, arr.toString()).apply()
    }

    /** Saves [bitmap] as a new image and returns it. */
    fun add(context: Context, name: String, bitmap: Bitmap): SavedImage {
        val id = "img_" + System.currentTimeMillis()
        FaceStore.save(context, id, bitmap)
        val item = SavedImage(id, name)
        val updated = all(context).toMutableList().apply { add(item) }
        saveIndex(context, updated)
        return item
    }

    fun rename(context: Context, id: String, name: String) {
        saveIndex(context, all(context).map { if (it.id == id) it.copy(name = name) else it })
    }

    fun delete(context: Context, id: String) {
        FaceStore.deleteFile(context, id)
        saveIndex(context, all(context).filterNot { it.id == id })
        if (AppPrefs.getActiveImageId(context) == id) {
            AppPrefs.setActiveImageId(context, null)
        }
        AppPrefs.clearWidgetImageReferences(context, id)
    }

    fun get(context: Context, id: String?): SavedImage? =
        all(context).firstOrNull { it.id == id }

    fun load(context: Context, id: String?): Bitmap? {
        if (id.isNullOrEmpty()) return null
        return FaceStore.load(FaceStore.pathFor(context, id))
    }

    /** Default name for the next image, e.g. "Image 3". */
    fun nextDefaultName(context: Context): String = "Image ${all(context).size + 1}"
}
