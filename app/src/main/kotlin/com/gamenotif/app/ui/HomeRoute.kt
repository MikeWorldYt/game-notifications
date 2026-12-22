// Wires the home list to the tasks view model, including the Undo snackbars for delete, claim and skip.
package com.gamenotif.app.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(
    viewModel: TasksViewModel,
    updateViewModel: UpdateViewModel,
    permissions: PermissionStatus,
    snackbarHostState: SnackbarHostState,
    showAccountsBanner: Boolean,
    onPermissionsChanged: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccounts: () -> Unit,
    onDismissAccountsBanner: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val images by viewModel.images.collectAsStateWithLifecycle()
    val skipped by viewModel.skipped.collectAsStateWithLifecycle()
    val updateState by updateViewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    HomeScreen(
        tasks = tasks,
        images = images,
        skipped = skipped,
        permissions = permissions,
        updateState = updateState,
        onUpdate = updateViewModel::update,
        onLater = updateViewModel::later,
        snackbarHostState = snackbarHostState,
        onPermissionsChanged = onPermissionsChanged,
        showAccountsBanner = showAccountsBanner,
        onOpenSettings = onOpenSettings,
        onOpenAccounts = onOpenAccounts,
        onDismissAccountsBanner = onDismissAccountsBanner,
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
                if (snackbarHostState.showUndo("Skipped")) viewModel.restore(task)
            }
        },
        onEdit = { task ->
            // A pending Undo would restore the pre-edit snapshot over the edit, so it is dropped first.
            snackbarHostState.currentSnackbarData?.dismiss()
            onEdit(task.id)
        },
    )
}
