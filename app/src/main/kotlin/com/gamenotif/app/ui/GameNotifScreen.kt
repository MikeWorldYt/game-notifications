// Root composable: switches between list, create, edit and account-link screens and refreshes permissions and alarms on every resume.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import com.gamenotif.app.GameNotifApp
import kotlinx.coroutines.launch

private const val HOYOLAB = "hoyolab"
private const val SKPORT = "skport"

@Composable
fun GameNotifScreen(
    viewModel: TasksViewModel,
    syncViewModel: SyncSettingsViewModel,
    hoyolabViewModel: LinkViewModel,
    skportViewModel: LinkViewModel,
    updateViewModel: UpdateViewModel,
) {
    val context = LocalContext.current
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val images by viewModel.images.collectAsStateWithLifecycle()
    val skipped by viewModel.skipped.collectAsStateWithLifecycle()
    val syncStatus by syncViewModel.syncStatus.collectAsStateWithLifecycle()
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()
    val hoyolabState by hoyolabViewModel.state.collectAsStateWithLifecycle()
    val skportState by skportViewModel.state.collectAsStateWithLifecycle()
    var creating by rememberSaveable { mutableStateOf(false) }
    var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var openLink by rememberSaveable { mutableStateOf<String?>(null) }
    var showSync by rememberSaveable { mutableStateOf(false) }
    var showQuiet by rememberSaveable { mutableStateOf(false) }
    var permissions by remember { mutableStateOf(PermissionStatus.read(context)) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissions = PermissionStatus.read(context)
        viewModel.resync()
    }
    BackHandler(enabled = creating || editingTaskId != null || openLink != null) {
        creating = false
        editingTaskId = null
        openLink = null
    }

    if (showSync) {
        SyncSettingsDialog(
            initialUrl = syncViewModel.syncBaseUrl,
            initialToken = syncViewModel.syncToken,
            updates = updateViewModel,
            snooze = (context.applicationContext as GameNotifApp).container.snoozeSettings,
            status = syncStatus,
            onSave = syncViewModel::saveSyncSettings,
            onSyncNow = syncViewModel::syncNow,
            onDismiss = { showSync = false },
        )
    }
    if (showQuiet) QuietHoursDialog(onDismiss = { showQuiet = false })
    val screen = Screen(creating, editingTaskId, openLink)
    AnimatedContent(targetState = screen, transitionSpec = { screenTransition() }, label = "screen") { shown ->
        val editingId = shown.editingId
        if (shown.link != null) {
            val linkViewModel = if (shown.link == SKPORT) skportViewModel else hoyolabViewModel
            Scaffold { padding ->
                LinkScreen(linkViewModel, onClose = { openLink = null }, modifier = Modifier.padding(padding))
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
                    reframeImage = viewModel::reframeImage,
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
                    links = listOf(hoyolabViewModel.editLink(hoyolabState), skportViewModel.editLink(skportState)),
                    stageImage = viewModel::stageImage,
                    reframeImage = viewModel::reframeImage,
                    discardImage = viewModel::discardStaged,
                    modifier = Modifier.padding(padding),
                )
            }
        } else {
            HomeScreen(
                tasks = tasks,
                images = images,
                skipped = skipped,
                permissions = permissions,
                updateState = updateState,
                onUpdate = updateViewModel::update,
                onLater = updateViewModel::later,
                snackbarHostState = snackbarHostState,
                onPermissionsChanged = { permissions = PermissionStatus.read(context) },
                onOpenSync = { showSync = true },
                onOpenQuietHours = { showQuiet = true },
                onOpenHoyolab = { openLink = HOYOLAB },
                onOpenSkport = { openLink = SKPORT },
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
                onSkip = { task ->
                    viewModel.skip(task.id)
                    scope.launch {
                        if (snackbarHostState.showUndo("Skipped")) viewModel.restore(task)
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
