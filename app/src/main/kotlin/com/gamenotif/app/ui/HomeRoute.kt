// Wires the home list to the tasks view model, including the Undo snackbars for delete, claim and skip.
package com.gamenotif.app.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.app.R
import com.gamenotif.core.NextFire
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import java.time.Instant
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(
    viewModel: TasksViewModel,
    updateViewModel: UpdateViewModel,
    permissions: PermissionStatus,
    snackbarHostState: SnackbarHostState,
    onPermissionsChanged: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenDone: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val images by viewModel.images.collectAsStateWithLifecycle()
    val skipped by viewModel.skipped.collectAsStateWithLifecycle()
    val graced by viewModel.graced.collectAsStateWithLifecycle()
    val leaving by viewModel.leaving.collectAsStateWithLifecycle()
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val markedDone = stringResource(R.string.snackbar_marked_done)
    val skippedText = stringResource(R.string.snackbar_skipped)
    val deletedText = stringResource(R.string.snackbar_task_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    // The task awaiting a value and whether it came from the swipe (skip) rather than the check button.
    var pendingRecharge by remember { mutableStateOf<Pair<Task, Boolean>?>(null) }

    fun completeClaim(task: Task, value: Long = 0) {
        viewModel.claim(task.id, value)
        scope.launch {
            if (snackbarHostState.showUndo(markedDone, undoLabel)) viewModel.restore(task)
        }
    }

    fun completeSkip(task: Task, value: Long = 0) {
        viewModel.skip(task.id, value)
        scope.launch {
            // A recurring card stays on home as the next cycle's card, so it reads as done rather than skipped.
            val message = if (task.params is TaskParams.Deadline) skippedText else markedDone
            if (snackbarHostState.showUndo(message, undoLabel)) viewModel.restore(task)
        }
    }

    pendingRecharge?.let { (task, skipped) ->
        val params = task.params as TaskParams.Recharge
        RechargeValueDialog(
            name = task.name,
            initial = NextFire.rechargeValueAt(params, Instant.now()),
            cap = params.cap,
            onDone = { value ->
                pendingRecharge = null
                if (skipped) completeSkip(task, value) else completeClaim(task, value)
            },
            onCancel = { pendingRecharge = null },
        )
    }

    HomeScreen(
        tasks = tasks,
        images = images,
        skipped = skipped,
        graced = graced,
        leaving = leaving,
        permissions = permissions,
        updateState = updateState,
        onUpdate = updateViewModel::update,
        onLater = updateViewModel::later,
        snackbarHostState = snackbarHostState,
        onPermissionsChanged = onPermissionsChanged,
        onOpenSettings = onOpenSettings,
        onOpenAccounts = onOpenAccounts,
        onOpenDone = onOpenDone,
        onCreate = onCreate,
        onDelete = { task ->
            viewModel.delete(task.id)
            scope.launch {
                if (snackbarHostState.showUndo(deletedText, undoLabel)) viewModel.restore(task) else viewModel.purgeImage(task.id)
            }
        },
        onClaim = { task ->
            if (task.params is TaskParams.Recharge) {
                pendingRecharge = task to false
            } else {
                completeClaim(task)
            }
        },
        onSkip = { task ->
            if (task.params is TaskParams.Recharge) {
                pendingRecharge = task to true
            } else {
                completeSkip(task)
            }
        },
        onEdit = { task ->
            // A pending Undo would restore the pre-edit snapshot over the edit, so it is dropped first.
            snackbarHostState.currentSnackbarData?.dismiss()
            onEdit(task.id)
        },
    )
}
