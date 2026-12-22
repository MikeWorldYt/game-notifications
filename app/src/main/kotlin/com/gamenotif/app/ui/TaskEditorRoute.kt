// Hosts the create and edit screens in their own scaffold so their snackbars and padding match the list.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.gamenotif.app.GameNotifApp
import kotlinx.coroutines.launch

@Composable
fun CreateRoute(viewModel: TasksViewModel, snackbarHostState: SnackbarHostState, onDone: () -> Unit) {
    val context = LocalContext.current
    val defaultZone = remember { (context.applicationContext as GameNotifApp).container.zoneSettings.zone.id }
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        CreateTaskScreen(
            onSave = { name, game, params, notification, imagePath ->
                viewModel.create(name, game, params, notification, imagePath)
                onDone()
            },
            onCancel = onDone,
            defaultZone = defaultZone,
            stageImage = viewModel::stageImage,
            reframeImage = viewModel::reframeImage,
            discardImage = viewModel::discardStaged,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
fun EditRoute(
    viewModel: TasksViewModel,
    taskId: String,
    snackbarHostState: SnackbarHostState,
    links: List<EditLink>,
    onSaved: () -> Unit,
    onClose: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        EditTaskScreen(
            taskId = taskId,
            load = viewModel::loadForEdit,
            onSave = { name, params, notification, image ->
                viewModel.update(taskId, name, params, notification, image) {
                    scope.launch { snackbarHostState.showSnackbar("Changes saved") }
                }
                onSaved()
            },
            onClose = onClose,
            links = links,
            stageImage = viewModel::stageImage,
            reframeImage = viewModel::reframeImage,
            discardImage = viewModel::discardStaged,
            modifier = Modifier.padding(padding),
        )
    }
}
