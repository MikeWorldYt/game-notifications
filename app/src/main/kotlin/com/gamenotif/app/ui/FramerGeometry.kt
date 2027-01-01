// Pan, zoom and crop math for the image framer, based on the zone of the card where the picture shows.
package com.gamenotif.app.ui

import android.graphics.RectF
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.gamenotif.app.data.ImageCrop
import kotlin.math.abs
import kotlin.math.max

// Pan is the picture center's shift from the frame center, in frame pixels.
internal fun frameCover(frame: Size, width: Int, height: Int) = max(frame.width / width, frame.height / height)

// Smallest zoom, relative to covering the frame, at which the picture still covers the visible zone.
internal fun minZoom(frame: Size, width: Int, height: Int) =
    max(frame.width * (1 - CUT_BOTTOM_X) / width, frame.height / height) / frameCover(frame, width, height)

// Any point of the picture, edges included, can be brought to the visible zone's center.
internal fun clampPan(pan: Offset, frame: Size, picture: Size): Offset {
    val zoneShift = frame.width * (CUT_TOP_X + CUT_BOTTOM_X) / 4
    return Offset(
        pan.x.coerceIn(zoneShift - picture.width / 2, zoneShift + picture.width / 2),
        pan.y.coerceIn(-picture.height / 2, picture.height / 2),
    )
}

// Near-flush edges stick to the frame so finger jitter does not leave a faded sliver.
internal fun snapPan(pan: Offset, frame: Size, picture: Size, distance: Float): Offset {
    fun snap(value: Float, flush: Float) = when {
        abs(value - flush) < distance -> flush
        abs(value + flush) < distance -> -flush
        else -> value
    }
    return Offset(snap(pan.x, (picture.width - frame.width) / 2), snap(pan.y, (picture.height - frame.height) / 2))
}

internal fun pictureBounds(frame: Size, picture: Size, pan: Offset): RectF {
    val left = (frame.width - picture.width) / 2 + pan.x
    val top = (frame.height - picture.height) / 2 + pan.y
    return RectF(left, top, left + picture.width, top + picture.height)
}

internal fun cropOf(frame: Size, width: Int, height: Int, total: Float, pan: Offset): ImageCrop {
    val centerX = width / 2f - pan.x / total
    val centerY = height / 2f - pan.y / total
    val halfW = frame.width / 2 / total
    val halfH = frame.height / 2 / total
    return ImageCrop(centerX - halfW, centerY - halfH, centerX + halfW, centerY + halfH)
}
