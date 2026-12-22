// Wires the home list to the tasks view model, including the Undo snackbars for delete, claim and skip.
package com.gamenotif.app.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.core.TaskParams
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
                // A recurring card stays on home as the next cycle's card, so it reads as done rather than skipped.
                val message = if (task.params is TaskParams.Deadline) "Skipped" else "Marked done"
                if (snackbarHostState.showUndo(message)) viewModel.restore(task)
            }
        },
        onEdit = { task ->
            // A pending Undo would restore the pre-edit snapshot over the edit, so it is dropped first.
            snackbarHostState.currentSnackbarData?.dismiss()
            onEdit(task.id)
        },
    )
}
