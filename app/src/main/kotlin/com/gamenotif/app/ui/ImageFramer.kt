// Full-screen editor that frames a picture to the card banner's shape, marking the zone the card shows.
package com.gamenotif.app.ui

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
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
import kotlin.math.ceil
import kotlin.math.floor

private const val TAG = "ImageFramer"
private const val MAX_ZOOM = 6f

@Composable
fun ImageFramer(path: String, onCancel: () -> Unit, onDone: (ImageCrop) -> Unit) {
    val image by produceState<ImageBitmap?>(null, path) {
        value = withContext(Dispatchers.IO) {
            BitmapFactory.decodeFile(sourceFileFor(path).path)?.asImageBitmap().also { if (it == null) Log.w(TAG, "Unreadable image $path") }
        }
    }
    // Zoom is relative to covering the frame.
    var zoom by remember(path) { mutableFloatStateOf(1f) }
    var pan by remember(path) { mutableStateOf(Offset.Zero) }
    var frame by remember { mutableStateOf(Size.Zero) }
    val cardColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = MaterialTheme.colorScheme.primary
    fun sizeAt(image: ImageBitmap) = (frameCover(frame, image.width, image.height) * zoom).let { Size(image.width * it, image.height * it) }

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
                            .background(cardColor)
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                            .onSizeChanged { frame = Size(it.width.toFloat(), it.height.toFloat()) }
                            .pointerInput(bitmap) {
                                detectTransformGestures { centroid, drag, gestureZoom, _ ->
                                    val lowest = minZoom(frame, bitmap.width, bitmap.height)
                                    val newZoom = (zoom * gestureZoom).coerceIn(lowest, MAX_ZOOM)
                                    val around = centroid - Offset(frame.width / 2, frame.height / 2)
                                    val moved = (pan - around) * (newZoom / zoom) + around + drag
                                    zoom = newZoom
                                    pan = clampPan(moved, frame, sizeAt(bitmap))
                                }
                            },
                    ) {
                        val bounds = pictureBounds(size, sizeAt(bitmap), pan)
                        // Rounded outward so no edge falls a pixel short.
                        val topLeft = IntOffset(floor(bounds.left).toInt(), floor(bounds.top).toInt())
                        val bottomRight = IntOffset(ceil(bounds.right).toInt(), ceil(bounds.bottom).toInt())
                        drawImage(bitmap, dstOffset = topLeft, dstSize = IntSize(bottomRight.x - topLeft.x, bottomRight.y - topLeft.y))
                        drawCutFade()
                        drawZoneOutline(outline)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
                    Button(
                        enabled = bitmap != null && frame.width > 0f,
                        onClick = {
                            bitmap?.let {
                                val total = frameCover(frame, it.width, it.height) * zoom
                                onDone(cropOf(frame, it.width, it.height, total, pan))
                            }
                        },
                    ) { Text(stringResource(R.string.action_done)) }
                }
            }
        }
    }
}
