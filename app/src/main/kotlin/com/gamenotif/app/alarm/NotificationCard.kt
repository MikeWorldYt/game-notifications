// Optional card styling for customized reminders: game accent and banner art, falling back to a plain card on any failure.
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

fun NotificationCompat.Builder.applyCard(resources: Resources, game: String, useBanner: Boolean, body: String) {
    GameCatalog.byName(game)?.let { setColor(it.accent.toInt()) }
    if (!useBanner) return
    val banner = bannerFor(game)?.let { decodeSampled(resources, it) } ?: return
    setLargeIcon(banner)
    setStyle(NotificationCompat.BigPictureStyle().bigPicture(banner).bigLargeIcon(null as Bitmap?).setSummaryText(body))
}

// Banners are full-size artwork; sampling keeps the bitmap small enough for the notification binder limit.
private fun decodeSampled(resources: Resources, @DrawableRes id: Int): Bitmap? = try {
    // Density scaling would enlarge drawable-folder art back past the sampled size.
    val bounds = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
        inScaled = false
    }
    BitmapFactory.decodeResource(resources, id, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= MAX_BANNER_WIDTH) sample *= 2
    BitmapFactory.decodeResource(
        resources,
        id,
        BitmapFactory.Options().apply {
            inSampleSize = sample
            inScaled = false
        },
    )
} catch (e: Resources.NotFoundException) {
    Log.w(TAG, "Banner $id missing, posting a plain notification", e)
    null
} catch (e: OutOfMemoryError) {
    Log.w(TAG, "Banner $id too large, posting a plain notification", e)
    null
}
