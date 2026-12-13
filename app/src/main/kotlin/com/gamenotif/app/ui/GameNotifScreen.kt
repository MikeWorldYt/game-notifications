// Root composable: switches between list, create, edit and HoYoLAB screens and refreshes permissions and alarms on every resume.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

private const val ENTER_MS = 280
private const val EXIT_MS = 180

@Composable
fun GameNotifScreen(viewModel: TasksViewModel, syncViewModel: SyncSettingsViewModel, hoyolabViewModel: HoyolabViewModel) {
    val context = LocalContext.current
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val images by viewModel.images.collectAsStateWithLifecycle()
    val syncStatus by syncViewModel.syncStatus.collectAsStateWithLifecycle()
    val hoyolabState by hoyolabViewModel.state.collectAsStateWithLifecycle()
    var creating by rememberSaveable { mutableStateOf(false) }
    var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var showHoyolab by rememberSaveable { mutableStateOf(false) }
    var showSync by rememberSaveable { mutableStateOf(false) }
    var showQuiet by rememberSaveable { mutableStateOf(false) }
    var permissions by remember { mutableStateOf(PermissionStatus.read(context)) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissions = PermissionStatus.read(context)
        viewModel.resync()
    }
    BackHandler(enabled = creating || editingTaskId != null || showHoyolab) {
        creating = false
        editingTaskId = null
        showHoyolab = false
    }

    if (showSync) {
        SyncSettingsDialog(
            initialUrl = syncViewModel.syncBaseUrl,
            initialToken = syncViewModel.syncToken,
            status = syncStatus,
            onSave = syncViewModel::saveSyncSettings,
            onSyncNow = syncViewModel::syncNow,
            onDismiss = { showSync = false },
        )
    }
    if (showQuiet) QuietHoursDialog(onDismiss = { showQuiet = false })
    val screen = Screen(creating, editingTaskId, showHoyolab)
    AnimatedContent(targetState = screen, transitionSpec = { screenTransition() }, label = "screen") { shown ->
        val editingId = shown.editingId
        if (shown.hoyolab) {
            Scaffold { padding ->
                HoyolabScreen(hoyolabViewModel, onClose = { showHoyolab = false }, modifier = Modifier.padding(padding))
            }
        } else if (shown.creating) {
            Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                CreateTaskScreen(
                    onSave = { name, game, params, notification, imagePath ->
                        viewModel.create(name, game, params, notification, imagePath)
                        creating = false
                    },
                    onCancel = { creating = false },
                    stageImage = viewModel::stageImage,
                    discardImage = viewModel::discardStaged,
                    modifier = Modifier.padding(padding),
                )
            }
        } else if (editingId != null) {
            Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                EditTaskScreen(
                    taskId = editingId,
                    load = viewModel::loadForEdit,
                    onSave = { name, params, notification, image ->
                        viewModel.update(editingId, name, params, notification, image) {
                            scope.launch { snackbarHostState.showSnackbar("Changes saved") }
                        }
                        editingTaskId = null
                    },
                    onClose = { if (editingTaskId == editingId) editingTaskId = null },
                    canSyncHoyolab = hoyolabViewModel::canSync,
                    onSyncHoyolab = hoyolabViewModel::syncNow,
                    hoyolabStatus = if (hoyolabState.busy) "Contacting HoYoLAB..." else hoyolabState.status,
                    stageImage = viewModel::stageImage,
                    discardImage = viewModel::discardStaged,
                    modifier = Modifier.padding(padding),
                )
            }
        } else {
            HomeScreen(
                tasks = tasks,
                images = images,
                permissions = permissions,
                snackbarHostState = snackbarHostState,
                onPermissionsChanged = { permissions = PermissionStatus.read(context) },
                onOpenSync = { showSync = true },
                onOpenQuietHours = { showQuiet = true },
                onOpenHoyolab = { showHoyolab = true },
                onCreate = { creating = true },
                onDelete = { task ->
                    viewModel.delete(task.id)
                    scope.launch {
                        if (snackbarHostState.showUndo("Task deleted")) viewModel.restore(task) else viewModel.purgeImage(task.id)
                    }
                },
                onClaim = { task ->
                    viewModel.claim(task.id)
                    scope.launch {
                        if (snackbarHostState.showUndo("Marked done")) viewModel.restore(task)
                    }
                },
                onEdit = { task ->
                    // A pending Undo would restore the pre-edit snapshot over the edit, so it is dropped first.
                    snackbarHostState.currentSnackbarData?.dismiss()
                    editingTaskId = task.id
                },
            )
        }
    }
}

private data class Screen(val creating: Boolean, val editingId: String?, val hoyolab: Boolean) {
    val isList: Boolean get() = !creating && editingId == null && !hoyolab
}

// The create and edit screens rise over the list and sink back on close, so they read as a sheet-like layer.
private fun AnimatedContentTransitionScope<Screen>.screenTransition(): ContentTransform =
    if (!targetState.isList) {
        (fadeIn(tween(ENTER_MS)) + slideInVertically(tween(ENTER_MS)) { it / 8 }) togetherWith fadeOut(tween(EXIT_MS))
    } else {
        (fadeIn(tween(ENTER_MS)) togetherWith (fadeOut(tween(EXIT_MS)) + slideOutVertically(tween(EXIT_MS)) { it / 8 }))
            .apply { targetContentZIndex = -1f }
    }
