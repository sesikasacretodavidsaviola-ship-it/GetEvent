package com.ourapp.unievents.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupHelper {

    fun readJsonFromUri(context: Context, uri: Uri): String? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                input.bufferedReader().readText()
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Enregistre la sauvegarde dans Téléchargements/GetEvent/ pour que l'utilisateur la retrouve facilement.
     */
    fun saveBackupToDownloads(context: Context, json: String): Result<String> {
        val fileName = "GetEvent_sauvegarde_${timestamp()}.json"
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/json")
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/GetEvent")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return Result.failure(Exception("Impossible de créer le fichier"))
                resolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                Result.success("Téléchargements/GetEvent/$fileName")
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "GetEvent"
                ).apply { mkdirs() }
                val file = File(dir, fileName)
                file.writeText(json, Charsets.UTF_8)
                Result.success(file.absolutePath)
            }
        } catch (e: Exception) {
            // Secours : dossier privé de l'app
            try {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "backups")
                    ?: return Result.failure(e)
                dir.mkdirs()
                val file = File(dir, fileName)
                file.writeText(json, Charsets.UTF_8)
                Result.success(file.absolutePath)
            } catch (e2: Exception) {
                Result.failure(e2)
            }
        }
    }

    private fun timestamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
}
