// Loads a stored reminder image off the main thread for Compose; null while loading or when the file is gone.
package com.gamenotif.app.ui

import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "ReminderImage"

@Composable
fun rememberFileImage(path: String?): ImageBitmap? {
    val image by produceState<ImageBitmap?>(null, path) {
        value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                BitmapFactory.decodeFile(path)?.asImageBitmap().also { if (it == null) Log.w(TAG, "Unreadable image $path") }
            }
        }
    }
    return image
}
