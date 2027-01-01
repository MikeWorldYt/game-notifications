// List screen chrome: app bar, banners, permission prompts, task list and the new-task button.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.app.update.UpdateState
import com.gamenotif.core.Task

// Fixed so dynamic color cannot dull the main action.
private val FAB_VIOLET = Color(0xFF7C3AED)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    tasks: List<Task>,
    images: Map<String, String>,
    skipped: Set<String>,
    graced: Set<String>,
    leaving: Set<String>,
    permissions: PermissionStatus,
    updateState: UpdateState,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onPermissionsChanged: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccounts: () -> Unit,
    onOpenDone: () -> Unit,
    onCreate: () -> Unit,
    onDelete: (Task) -> Unit,
    onClaim: (Task) -> Unit,
    onSkip: (Task) -> Unit,
    onEdit: (Task) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GameNotif") },
                actions = {
                    IconButton(onClick = onOpenDone) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = stringResource(R.string.home_done))
                    }
                    IconButton(onClick = onOpenAccounts) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = stringResource(R.string.home_accounts))
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.home_settings))
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                containerColor = FAB_VIOLET,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.home_new_task)) },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            UpdateBanner(updateState, onUpdate, onLater)
            PermissionsPanel(permissions, onPermissionsChanged)
            TaskListScreen(tasks, images, skipped, graced, leaving, onDelete, onClaim, onSkip, onEdit, Modifier.weight(1f))
        }
    }
}
