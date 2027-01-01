// Full-screen editor that frames a picture to the card banner's shape, with the card's diagonal cut as a hint.
package com.gamenotif.app.ui

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gamenotif.app.R
import com.gamenotif.app.data.BANNER_ASPECT
import com.gamenotif.app.data.ImageCrop
import com.gamenotif.app.data.sourceFileFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "ImageFramer"
private const val MAX_ZOOM = 6f

@Composable
fun ImageFramer(path: String, onCancel: () -> Unit, onDone: (ImageCrop) -> Unit) {
    val image by produceState<ImageBitmap?>(null, path) {
        value = withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(sourceFileFor(path).path)?.asImageBitmap().also { if (it == null) Log.w(TAG, "Unreadable image $path") }
        }
    }
    // Pan is the image center's shift from the frame center, in frame pixels; zoom is relative to covering the frame.
    var zoom by remember(path) { mutableFloatStateOf(1f) }
    var pan by remember(path) { mutableStateOf(Offset.Zero) }
    var frame by remember { mutableStateOf(Size.Zero) }
    val cutColor = Color.Black.copy(alpha = 0.55f)

    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.systemBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.framer_title), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.framer_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val bitmap = image
                if (bitmap != null) {
                    Canvas(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(BANNER_ASPECT)
                            .clipToBounds()
                            .onSizeChanged { frame = Size(it.width.toFloat(), it.height.toFloat()) }
                            .pointerInput(bitmap) {
                                detectTransformGestures { centroid, drag, gestureZoom, _ ->
                                    val newZoom = (zoom * gestureZoom).coerceIn(1f, MAX_ZOOM)
                                    val around = centroid - Offset(frame.width / 2, frame.height / 2)
                                    val moved = (pan - around) * (newZoom / zoom) + around + drag
                                    zoom = newZoom
                                    pan = clampPan(moved, frame, bitmap, cover(bitmap, frame) * newZoom)
                                }
                            },
                    ) {
                        val total = cover(bitmap, frame) * zoom
                        val w = bitmap.width * total
                        val h = bitmap.height * total
                        drawImage(
                            bitmap,
                            dstOffset = IntOffset(((size.width - w) / 2 + pan.x).roundToInt(), ((size.height - h) / 2 + pan.y).roundToInt()),
                            dstSize = IntSize(w.roundToInt(), h.roundToInt()),
                        )
                        val cut = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(CUT_TOP_X * size.width, 0f)
                            lineTo(CUT_BOTTOM_X * size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(cut, cutColor)
                        drawPath(cut, Color.White.copy(alpha = 0.6f), style = Stroke(width = 1.dp.toPx()))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
                    Button(
                        enabled = bitmap != null && frame.width > 0f,
                        onClick = { bitmap?.let { onDone(cropOf(frame, it, cover(it, frame) * zoom, pan)) } },
                    ) { Text(stringResource(R.string.action_done)) }
                }
            }
        }
    }
}

private fun cover(image: ImageBitmap, frame: Size) = max(frame.width / image.width, frame.height / image.height)

// Keeps the frame fully inside the scaled image so no empty space shows.
private fun clampPan(pan: Offset, frame: Size, image: ImageBitmap, total: Float): Offset {
    val maxX = ((image.width * total - frame.width) / 2).coerceAtLeast(0f)
    val maxY = ((image.height * total - frame.height) / 2).coerceAtLeast(0f)
    return Offset(pan.x.coerceIn(-maxX, maxX), pan.y.coerceIn(-maxY, maxY))
}

private fun cropOf(frame: Size, image: ImageBitmap, total: Float, pan: Offset): ImageCrop {
    val centerX = image.width / 2f - pan.x / total
    val centerY = image.height / 2f - pan.y / total
    val halfW = frame.width / 2 / total
    val halfH = frame.height / 2 / total
    return ImageCrop(centerX - halfW, centerY - halfH, centerX + halfW, centerY + halfH)
}
