package com.example.funnyclock.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream

/**
 * Saves and loads the cropped face photos in internal storage
 * (filesDir/faces/<name>.png). No runtime permission required.
 */
object FaceStore {

    private fun facesDir(context: Context): File {
        val dir = File(context.filesDir, "faces")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** Saves [bitmap] as PNG and returns its absolute path. */
    fun save(context: Context, name: String, bitmap: Bitmap): String {
        val file = File(facesDir(context), "$name.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file.absolutePath
    }

    /** Returns the absolute path a given image name would have (without saving). */
    fun pathFor(context: Context, name: String): String =
        File(facesDir(context), "$name.png").absolutePath

    /** Deletes the stored image file for [name], if present. */
    fun deleteFile(context: Context, name: String) {
        val file = File(facesDir(context), "$name.png")
        if (file.exists()) file.delete()
    }

    /** Loads a bitmap from [path], or null if missing / unreadable. */
    fun load(path: String?): Bitmap? {
        if (path.isNullOrEmpty()) return null
        val file = File(path)
        if (!file.exists()) return null
        return try {
            BitmapFactory.decodeFile(path)
        } catch (e: Exception) {
            null
        }
    }
}
