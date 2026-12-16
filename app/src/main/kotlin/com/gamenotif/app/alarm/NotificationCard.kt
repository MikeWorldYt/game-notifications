// Card styling: game accent plus the reminder image or game banner, falling back to a plain card on any failure.
package com.gamenotif.app.alarm

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import com.gamenotif.app.data.catalog.GameCatalog
import com.gamenotif.app.ui.bannerFor

private const val TAG = "NotificationCard"
private const val MAX_BANNER_WIDTH = 720

fun NotificationCompat.Builder.applyCard(
    resources: Resources,
    game: String,
    imagePath: String?,
    showImage: Boolean,
    body: String,
) {
    GameCatalog.byName(game)?.let { setColor(it.accent.toInt()) }
    if (!showImage) return
    val image = imagePath?.let(::decodeCustom) ?: bannerFor(game)?.let { decodeBanner(resources, it) } ?: return
    setLargeIcon(image)
    setStyle(NotificationCompat.BigPictureStyle().bigPicture(image).bigLargeIcon(null as Bitmap?).setSummaryText(body))
}

private fun decodeCustom(path: String): Bitmap? =
    decodeSampled(path) { BitmapFactory.decodeFile(path, it) }

private fun decodeBanner(resources: Resources, @DrawableRes id: Int): Bitmap? =
    decodeSampled("banner $id") { BitmapFactory.decodeResource(resources, id, it) }

// Images are full-size artwork; sampling keeps the bitmap small enough for the notification binder limit.
private fun decodeSampled(source: String, decode: (BitmapFactory.Options) -> Bitmap?): Bitmap? = try {
    // Density scaling would enlarge drawable-folder art back past the sampled size.
    val bounds = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
        inScaled = false
    }
    decode(bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= MAX_BANNER_WIDTH) sample *= 2
    decode(
        BitmapFactory.Options().apply {
            inSampleSize = sample
            inScaled = false
        },
    ).also { if (it == null) Log.w(TAG, "Unreadable $source") }
} catch (e: Resources.NotFoundException) {
    Log.w(TAG, "Missing $source", e)
    null
} catch (e: OutOfMemoryError) {
    Log.w(TAG, "Too large: $source", e)
    null
}
