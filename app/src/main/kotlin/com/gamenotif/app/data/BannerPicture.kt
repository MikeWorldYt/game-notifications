// Draws a picture into a banner frame, dissolving any edge that falls inside it so no hard line shows.
package com.gamenotif.app.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader

private const val FEATHER = 0.25f
private const val EDGE_TOLERANCE = 0.5f

// Edges short of the frame by a sub-pixel are stretched to it, so they never leave a hairline.
private fun RectF.flushed(width: Float, height: Float) = RectF(
    if (left <= EDGE_TOLERANCE) minOf(left, 0f) else left,
    if (top <= EDGE_TOLERANCE) minOf(top, 0f) else top,
    if (right >= width - EDGE_TOLERANCE) maxOf(right, width) else right,
    if (bottom >= height - EDGE_TOLERANCE) maxOf(bottom, height) else bottom,
)

fun RectF.covers(width: Float, height: Float) = flushed(width, height).let { it.left <= 0f && it.top <= 0f && it.right >= width && it.bottom >= height }

// Shared by the framer and the stored image, so both look the same.
fun Canvas.drawBannerPicture(picture: Bitmap, bounds: RectF, width: Float, height: Float) {
    val layer = saveLayer(0f, 0f, width, height, null)
    val shown = bounds.flushed(width, height)
    drawBitmap(picture, null, shown, Paint(Paint.FILTER_BITMAP_FLAG))
    val feather = FEATHER * height
    val paint = Paint().apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN) }
    fun fade(x0: Float, y0: Float, x1: Float, y1: Float) {
        paint.shader = LinearGradient(x0, y0, x1, y1, Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP)
        drawRect(0f, 0f, width, height, paint)
    }
    if (shown.left > 0f) fade(shown.left, 0f, shown.left + feather, 0f)
    if (shown.top > 0f) fade(0f, shown.top, 0f, shown.top + feather)
    if (shown.right < width) fade(shown.right, 0f, shown.right - feather, 0f)
    if (shown.bottom < height) fade(0f, shown.bottom, 0f, shown.bottom - feather)
    restoreToCount(layer)
}
