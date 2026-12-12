// Edit flow: the create form's last step, prefilled from the stored reminder, with game and type fixed.
package com.gamenotif.app.ui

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
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import java.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    taskId: String,
    load: suspend (String) -> Pair<Task, NotificationPrefs>?,
    onSave: (name: String, params: TaskParams, notification: NotificationPrefs) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Saved with the form so a rotation keeps the user's unsaved edits instead of reloading the stored row.
    var loaded by rememberSaveable { mutableStateOf(false) }
    var form by rememberSaveable(stateSaver = TaskFormSaver) { mutableStateOf(TaskForm()) }
    var notification by rememberSaveable(stateSaver = NotificationPrefsSaver) { mutableStateOf(NotificationPrefs()) }
    val close by rememberUpdatedState(onClose)

    LaunchedEffect(taskId) {
        if (loaded) return@LaunchedEffect
        val target = load(taskId)
        if (target == null) {
            close()
            return@LaunchedEffect
        }
        form = target.first.toForm(Instant.now())
        notification = target.second
        loaded = true
    }
    BackHandler(onBack = onClose)

    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text("Edit reminder") },
            navigationIcon = {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (loaded) SaveButton(form, notification) { name, _, params, prefs -> onSave(name, params, prefs) }
            },
        )
        if (loaded) {
            TaskFormStep(
                game = null,
                preset = null,
                form = form,
                serverIndex = 0,
                notification = notification,
                onFormChange = { form = it },
                onNotificationChange = { notification = it },
                onServerChange = {},
                onChangeGame = null,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
