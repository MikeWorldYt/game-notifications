// Optional custom card image in the create and edit forms; without one the card shows the game banner.
package com.gamenotif.app.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.data.ImageCrop

@Composable
fun ImageSection(game: String, form: TaskForm, imagePath: String?, onPicked: (Uri) -> Unit, onFramed: (ImageCrop) -> Unit, onRemove: () -> Unit) {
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
    FormSection(stringResource(R.string.image_title)) {
        ImagePreviewCard(game, form, imagePath)
        if (imagePath == null) {
            ActionRow { OutlinedButton(onClick = pick) { Text(stringResource(R.string.image_choose)) } }
        } else {
            CustomImageActions(onAdjust = { framing = true }, onChange = pick, onReset = onRemove)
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

@Composable
private fun CustomImageActions(onAdjust: () -> Unit, onChange: () -> Unit, onReset: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onReset) { Text(stringResource(R.string.image_use_default)) }
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onAdjust) { Text(stringResource(R.string.image_adjust)) }
        OutlinedButton(onClick = onChange) { Text(stringResource(R.string.image_change)) }
    }
}
