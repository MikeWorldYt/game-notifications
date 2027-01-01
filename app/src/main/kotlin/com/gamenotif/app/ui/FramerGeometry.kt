// Pan, zoom and crop math for the image framer: the picture always covers everything the card can show of it.
package com.gamenotif.app.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.gamenotif.app.data.ImageCrop
import kotlin.math.max

// Pan is the picture center's shift from the frame center, in frame pixels.
internal fun frameCover(frame: Size, width: Int, height: Int) = max(frame.width / width, frame.height / height)

// Smallest zoom, relative to covering the frame, at which the picture still covers the zone and its fade.
internal fun minZoom(frame: Size, width: Int, height: Int) =
    max((frame.width - fadeStart(frame)) / width, frame.height / height) / frameCover(frame, width, height)

internal fun clampPan(pan: Offset, frame: Size, picture: Size): Offset {
    // Bounds of the shift that keep the right edge on the frame's and the left edge past the fade.
    val minX = (frame.width - picture.width) / 2
    val maxX = fadeStart(frame) - minX
    val maxY = ((picture.height - frame.height) / 2).coerceAtLeast(0f)
    // At the smallest zoom rounding can leave maxX a hair under minX.
    return Offset(pan.x.coerceIn(minX, max(minX, maxX)), pan.y.coerceIn(-maxY, maxY))
}

internal fun pictureBounds(frame: Size, picture: Size, pan: Offset) =
    Rect(Offset((frame.width - picture.width) / 2 + pan.x, (frame.height - picture.height) / 2 + pan.y), picture)

internal fun cropOf(frame: Size, width: Int, height: Int, total: Float, pan: Offset): ImageCrop {
    val centerX = width / 2f - pan.x / total
    val centerY = height / 2f - pan.y / total
    val halfW = frame.width / 2 / total
    val halfH = frame.height / 2 / total
    return ImageCrop(centerX - halfW, centerY - halfH, centerX + halfW, centerY + halfH)
}
