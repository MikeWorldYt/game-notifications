// Edit flow: the create form's last step, prefilled from the stored reminder, with game and type fixed.
package com.gamenotif.app.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.core.TaskParams
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    taskId: String,
    load: suspend (String) -> TasksViewModel.EditSnapshot?,
    onSave: (name: String, params: TaskParams, notification: NotificationPrefs, image: TasksViewModel.ImageChange) -> Unit,
    stageImage: (uri: Uri, staged: String?, original: String?, onStaged: (String) -> Unit) -> Unit,
    discardImage: (staged: String?, original: String?) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Saved with the form so a rotation keeps the user's unsaved edits instead of reloading the stored row.
    var loaded by rememberSaveable { mutableStateOf(false) }
    var form by rememberSaveable(stateSaver = TaskFormSaver) { mutableStateOf(TaskForm()) }
    var notification by rememberSaveable(stateSaver = NotificationPrefsSaver) { mutableStateOf(NotificationPrefs()) }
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
        notification = target.prefs
        originalImage = target.imagePath
        imagePath = target.imagePath
        loaded = true
    }
    BackHandler(onBack = closeDiscarding)

    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text("Edit reminder") },
            navigationIcon = {
                IconButton(onClick = closeDiscarding) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (loaded) SaveButton(form, notification, imagePath) { name, _, params, prefs, image ->
                    onSave(name, params, prefs, TasksViewModel.ImageChange(originalImage, image))
                }
            },
        )
        if (loaded) {
            TaskFormStep(
                game = null,
                preset = null,
                form = form,
                serverIndex = 0,
                notification = notification,
                imagePath = imagePath,
                onImagePicked = { stageImage(it, imagePath, originalImage) { path -> imagePath = path } },
                onImageRemoved = {
                    discardImage(imagePath, originalImage)
                    imagePath = null
                },
                onFormChange = { form = it },
                onNotificationChange = { notification = it },
                onServerChange = {},
                onChangeGame = null,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
