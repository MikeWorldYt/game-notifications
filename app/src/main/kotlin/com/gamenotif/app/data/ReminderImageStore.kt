// Keeps reminder images in app-private storage so they outlive the picker's temporary URI grant.
package com.gamenotif.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class ReminderImageStore(private val context: Context) {
    private val dir get() = File(context.filesDir, DIR_NAME)

    // Decoding goes through ImageDecoder so EXIF rotation is applied and the full bitmap is never held.
    suspend fun import(uri: Uri): String = withContext(Dispatchers.IO) {
        dir.mkdirs()
        val target = File(dir, "${UUID.randomUUID()}.jpg")
        val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            if (width > MAX_WIDTH) {
                decoder.setTargetSize(MAX_WIDTH, (info.size.height.toLong() * MAX_WIDTH / width).toInt().coerceAtLeast(1))
            }
        }
        try {
            target.outputStream().use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, QUALITY, out)) { "JPEG compression failed" }
            }
        } catch (e: Exception) {
            target.delete()
            throw e
        } finally {
            bitmap.recycle()
        }
        target.absolutePath
    }

    suspend fun delete(path: String?) {
        if (path == null) return
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (file.exists() && !file.delete()) Log.w(TAG, "Could not delete image $path")
        }
    }

    private companion object {
        const val TAG = "ReminderImageStore"
        const val DIR_NAME = "reminder_images"
        const val MAX_WIDTH = 1280
        const val QUALITY = 85
    }
}
