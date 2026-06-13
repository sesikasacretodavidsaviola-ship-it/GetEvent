package com.ourapp.unievents.util

import android.content.Context
import android.net.Uri
import java.io.File

object ImageStorageHelper {
    private const val IMAGE_DIR = "event_images"

    fun saveEventImage(context: Context, sourceUri: Uri): String? {
        return try {
            val dir = File(context.filesDir, IMAGE_DIR).apply { mkdirs() }
            val dest = File(dir, "event_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            if (dest.exists() && dest.length() > 0) dest.absolutePath else null
        } catch (_: Exception) {
            null
        }
    }

    fun resolveImageFile(path: String?): File? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        return if (file.exists()) file else null
    }

    fun hasImage(path: String?): Boolean = resolveImageFile(path) != null
}
