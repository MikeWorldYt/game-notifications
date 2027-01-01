// Keeps reminder images in app-private storage so they outlive the picker's temporary URI grant.
package com.gamenotif.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.RectF
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.math.roundToInt

// Width over height of the card banner; stored images are framed to it so the editor matches the card.
const val BANNER_ASPECT = 2.4f

// Region of the downscaled original, in its own pixels, that the banner shows; it may extend past the picture.
data class ImageCrop(val left: Float, val top: Float, val right: Float, val bottom: Float)

// The framed image is X.jpg, or X.png when partly transparent, beside its original X.src.jpg; older images have none.
private fun sourcePathOf(path: String) = path.substringBeforeLast('.') + ".src.jpg"

fun sourceFileFor(path: String): File = File(sourcePathOf(path)).takeIf { it.exists() } ?: File(path)

class ReminderImageStore(private val context: Context) {
    private val dir get() = File(context.filesDir, DIR_NAME)

    // Decoding goes through ImageDecoder so EXIF rotation is applied and the full bitmap is never held.
    suspend fun import(uri: Uri): String = withContext(Dispatchers.IO) {
        dir.mkdirs()
        val target = File(dir, "${UUID.randomUUID()}.jpg")
        val source = File(sourcePathOf(target.path))
        val bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val width = info.size.width
            if (width > MAX_WIDTH) {
                decoder.setTargetSize(MAX_WIDTH, (info.size.height.toLong() * MAX_WIDTH / width).toInt().coerceAtLeast(1))
            }
        }
        try {
            write(bitmap, source)
            render(bitmap, coverCrop(bitmap.width, bitmap.height), target)
        } catch (e: Exception) {
            target.delete()
            source.delete()
            throw e
        } finally {
            bitmap.recycle()
        }
        target.absolutePath
    }

    // Writes a new file pair so the stored image stays intact until the edit is saved or discarded.
    suspend fun reframe(path: String, crop: ImageCrop): String = withContext(Dispatchers.IO) {
        dir.mkdirs()
        val original = sourceFileFor(path)
        val bitmap = checkNotNull(BitmapFactory.decodeFile(original.path)) { "Unreadable image ${original.path}" }
        val placed = place(bitmap, crop)
        val covered = placed.bounds.covers(placed.width.toFloat(), placed.height.toFloat())
        val target = File(dir, "${UUID.randomUUID()}.${if (covered) "jpg" else "png"}")
        val source = File(sourcePathOf(target.path))
        try {
            original.copyTo(source)
            render(bitmap, crop, target)
        } catch (e: Exception) {
            target.delete()
            source.delete()
            throw e
        } finally {
            bitmap.recycle()
        }
        target.absolutePath
    }

    suspend fun delete(path: String?) {
        if (path == null) return
        withContext(Dispatchers.IO) {
            listOf(File(path), File(sourcePathOf(path))).forEach { file ->
                if (file.exists() && !file.delete()) Log.w(TAG, "Could not delete image ${file.path}")
            }
        }
    }

    // Same framing the editor starts from: the banner shape centered at full zoom-out.
    private fun coverCrop(width: Int, height: Int): ImageCrop {
        val cropW = minOf(width.toFloat(), height * BANNER_ASPECT)
        val cropH = cropW / BANNER_ASPECT
        val left = (width - cropW) / 2
        val top = (height - cropH) / 2
        return ImageCrop(left, top, left + cropW, top + cropH)
    }

    private class Placement(val width: Int, val height: Int, val bounds: RectF)

    private fun place(source: Bitmap, crop: ImageCrop): Placement {
        val cropW = crop.right - crop.left
        val outW = minOf(MAX_WIDTH, cropW.roundToInt()).coerceAtLeast(1)
        val scale = outW / cropW
        // Rounded down so a crop inside the picture never leaves an empty row.
        val outH = ((crop.bottom - crop.top) * scale).toInt().coerceAtLeast(1)
        val bounds = RectF(-crop.left * scale, -crop.top * scale, (source.width - crop.left) * scale, (source.height - crop.top) * scale)
        return Placement(outW, outH, bounds)
    }

    private fun render(source: Bitmap, crop: ImageCrop, target: File) {
        val placed = place(source, crop)
        val out = Bitmap.createBitmap(placed.width, placed.height, Bitmap.Config.ARGB_8888)
        try {
            Canvas(out).drawBannerPicture(source, placed.bounds, placed.width.toFloat(), placed.height.toFloat())
            write(out, target)
        } finally {
            out.recycle()
        }
    }

    private fun write(bitmap: Bitmap, file: File) {
        val format = if (file.extension == "png") Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        file.outputStream().use { out ->
            check(bitmap.compress(format, QUALITY, out)) { "$format compression failed" }
        }
    }

    private companion object {
        const val TAG = "ReminderImageStore"
        const val DIR_NAME = "reminder_images"
        const val MAX_WIDTH = 1280
        const val QUALITY = 85
    }
}
