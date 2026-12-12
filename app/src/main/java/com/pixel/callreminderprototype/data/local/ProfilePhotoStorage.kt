package com.pixel.callreminderprototype.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

class ProfilePhotoStorage(private val context: Context) {
    private val avatarFile: File
        get() = File(context.applicationContext.filesDir, "profile_avatar.jpg")

    fun existingPhotoPath(): String? {
        val file = avatarFile
        return if (file.exists() && file.length() > 0L) file.absolutePath else null
    }

    suspend fun saveFromUri(uri: Uri): String = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val original = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: throw IllegalStateException("Could not open selected image.")

        val maxSide = 640f
        val largest = max(original.width, original.height).toFloat().coerceAtLeast(1f)
        val scale = min(1f, maxSide / largest)
        val targetW = max(1, (original.width * scale).toInt())
        val targetH = max(1, (original.height * scale).toInt())
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(original, targetW, targetH, true).also {
                if (it !== original) original.recycle()
            }
        } else {
            original
        }

        val dest = avatarFile
        FileOutputStream(dest).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        scaled.recycle()
        dest.absolutePath
    }

    fun clear() {
        val dest = avatarFile
        if (dest.exists()) {
            dest.delete()
        }
    }
}
