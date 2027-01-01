// Edit flow: the create form's last step, prefilled from the stored reminder, with game and type fixed.
package com.gamenotif.app.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.data.ImageCrop
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.core.TaskParams
import kotlinx.coroutines.launch
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    taskId: String,
    load: suspend (String) -> TasksViewModel.EditSnapshot?,
    onSave: (name: String, params: TaskParams, notification: NotificationPrefs, image: TasksViewModel.ImageChange) -> Unit,
    stageImage: (uri: Uri, staged: String?, original: String?, onStaged: (String) -> Unit) -> Unit,
    reframeImage: (staged: String, original: String?, crop: ImageCrop, onDone: (String) -> Unit) -> Unit,
    discardImage: (staged: String?, original: String?) -> Unit,
    onClose: () -> Unit,
    links: List<EditLink>,
    modifier: Modifier = Modifier,
) {
    var linkIndex by rememberSaveable { mutableStateOf(-1) }
    val scope = rememberCoroutineScope()
    // Saved with the form so a rotation keeps the user's unsaved edits instead of reloading the stored row.
    var loaded by rememberSaveable { mutableStateOf(false) }
    var form by rememberSaveable(stateSaver = TaskFormSaver) { mutableStateOf(TaskForm()) }
    var notification by rememberSaveable(stateSaver = NotificationPrefsSaver) { mutableStateOf(NotificationPrefs()) }
    // Taken from the stored row, so typing in a visible rate field can never hide it.
    var fixedRate by rememberSaveable { mutableStateOf(false) }
    var fixedReset by rememberSaveable { mutableStateOf(false) }
    var originalImage by rememberSaveable { mutableStateOf<String?>(null) }
    var imagePath by rememberSaveable { mutableStateOf<String?>(null) }
    val close by rememberUpdatedState(onClose)
    val closeDiscarding = {
        discardImage(imagePath, originalImage)
        onClose()
    }

    LaunchedEffect(taskId) {
        if (loaded) return@LaunchedEffect
        val target = load(taskId)
        if (target == null) {
            close()
            return@LaunchedEffect
        }
        form = target.task.toForm(Instant.now())
        fixedRate = target.task.usesCatalogRate()
        fixedReset = target.task.usesCatalogReset()
        notification = target.prefs
        originalImage = target.imagePath
        imagePath = target.imagePath
        linkIndex = links.indexOfFirst { it.canSync(target.task) }
        loaded = true
    }
    BackHandler(onBack = closeDiscarding)

    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text(stringResource(R.string.edit_title)) },
            navigationIcon = {
                IconButton(onClick = closeDiscarding) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                }
            },
            actions = {
                if (loaded) SaveButton(form, notification, imagePath) { name, _, params, prefs, image ->
                    onSave(name, params, prefs, TasksViewModel.ImageChange(originalImage, image))
                }
            },
        )
        val link = links.getOrNull(linkIndex)
        if (loaded && link != null) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                // Only the synced fields are refreshed from the stored row, so other unsaved edits survive.
                TextButton(onClick = {
                    link.sync {
                        scope.launch {
                            val synced = load(taskId)?.task?.toForm(Instant.now()) ?: return@launch
                            form = if (link.texts.syncsCap) {
                                form.copy(
                                    rechargeCurrent = synced.rechargeCurrent,
                                    rechargeCap = synced.rechargeCap,
                                    rechargeTarget = synced.rechargeTarget,
                                )
                            } else {
                                form.copy(rechargeCurrent = synced.rechargeCurrent)
                            }
                        }
                    }
                }) { Text(stringResource(link.texts.sync)) }
                val context = LocalContext.current
                val status = if (link.busy) stringResource(link.texts.busy) else link.status?.resolve(context).orEmpty()
                Text(status, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            }
        }
        if (loaded) {
            TaskFormStep(
                game = null,
                preset = null,
                form = form,
                serverIndex = 0,
                notification = notification,
                imagePath = imagePath,
                onImagePicked = { stageImage(it, imagePath, originalImage) { path -> imagePath = path } },
                onImageFramed = { crop -> imagePath?.let { reframeImage(it, originalImage, crop) { path -> imagePath = path } } },
                onImageRemoved = {
                    discardImage(imagePath, originalImage)
                    imagePath = null
                },
                onFormChange = { form = it },
                onNotificationChange = { notification = it },
                onServerChange = {},
                onChangeGame = null,
                modifier = Modifier.weight(1f),
                fixedRate = fixedRate,
                fixedReset = fixedReset,
            )
        }
    }
}
