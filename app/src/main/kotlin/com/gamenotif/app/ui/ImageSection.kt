// Optional custom card image in the create and edit forms; without one the card shows the game banner.
package com.gamenotif.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.gamenotif.app.data.BANNER_ASPECT
import com.gamenotif.app.data.ImageCrop

@Composable
fun ImageSection(imagePath: String?, onPicked: (Uri) -> Unit, onFramed: (ImageCrop) -> Unit, onRemove: () -> Unit) {
    var framing by rememberSaveable { mutableStateOf(false) }
    // The pick is copied asynchronously, so the editor opens once the new path arrives.
    var openOnNewImage by rememberSaveable { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            openOnNewImage = true
            onPicked(uri)
        }
    }
    val pick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    LaunchedEffect(imagePath) {
        if (openOnNewImage && imagePath != null) {
            openOnNewImage = false
            framing = true
        }
    }
    val preview = rememberFileImage(imagePath)
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Image", style = MaterialTheme.typography.titleMedium)
            if (imagePath == null) {
                Text(
                    "The game banner is used unless you pick an image.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = pick) { Text("Choose image") }
            } else {
                preview?.let {
                    Image(
                        bitmap = it,
                        contentDescription = "Selected image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(BANNER_ASPECT).clip(MaterialTheme.shapes.medium),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { framing = true }) { Text("Adjust") }
                    OutlinedButton(onClick = pick) { Text("Replace") }
                    TextButton(onClick = onRemove) { Text("Use game banner") }
                }
            }
        }
    }
    if (framing && imagePath != null) {
        ImageFramer(
            path = imagePath,
            onCancel = { framing = false },
            onDone = {
                framing = false
                onFramed(it)
            },
        )
    }
}
