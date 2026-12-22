// List screen chrome: collapsing app bar, permission prompts, task list and the new-task button.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.gamenotif.app.update.UpdateState
import com.gamenotif.core.Task

private const val FAB_COLLAPSE_FRACTION = 0.5f

// Fixed so dynamic color cannot dull the main action.
private val FAB_VIOLET = Color(0xFF7C3AED)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    tasks: List<Task>,
    images: Map<String, String>,
    skipped: Set<String>,
    permissions: PermissionStatus,
    updateState: UpdateState,
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onPermissionsChanged: () -> Unit,
    onOpenSync: () -> Unit,
    onOpenQuietHours: () -> Unit,
    onOpenHoyolab: () -> Unit,
    onOpenSkport: () -> Unit,
    onCreate: () -> Unit,
    onDelete: (Task) -> Unit,
    onClaim: (Task) -> Unit,
    onSkip: (Task) -> Unit,
    onEdit: (Task) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                title = { Text("GameNotif") },
                actions = {
                    IconButton(onClick = onOpenQuietHours) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Sleep hours")
                    }
                    IconButton(onClick = onOpenHoyolab) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = "HoYoLAB")
                    }
                    IconButton(onClick = onOpenSkport) {
                        Icon(Icons.Filled.Person, contentDescription = "SKPORT")
                    }
                    IconButton(onClick = onOpenSync) {
                        Icon(Icons.Filled.Settings, contentDescription = "Sync settings")
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreate,
                containerColor = FAB_VIOLET,
                contentColor = Color.White,
                expanded = scrollBehavior.state.collapsedFraction < FAB_COLLAPSE_FRACTION,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New task") },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            UpdateBanner(updateState, onUpdate, onLater)
            PermissionsPanel(permissions, onPermissionsChanged)
            TaskListScreen(tasks, images, skipped, onDelete, onClaim, onSkip, onEdit, Modifier.weight(1f))
        }
    }
}
