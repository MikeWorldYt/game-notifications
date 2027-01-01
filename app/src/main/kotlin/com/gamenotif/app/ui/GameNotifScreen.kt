// Root composable: switches between list, create, edit, settings and account screens and refreshes permissions and alarms on every resume.
package com.gamenotif.app.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gamenotif.app.GameNotifApp

@Composable
fun GameNotifScreen(
    viewModel: TasksViewModel,
    syncViewModel: SyncSettingsViewModel,
    hoyolabViewModel: LinkViewModel,
    skportViewModel: LinkViewModel,
    updateViewModel: UpdateViewModel,
) {
    val context = LocalContext.current
    val hoyolabState by hoyolabViewModel.state.collectAsStateWithLifecycle()
    val skportState by skportViewModel.state.collectAsStateWithLifecycle()
    var creating by rememberSaveable { mutableStateOf(false) }
    var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var openLink by rememberSaveable { mutableStateOf<String?>(null) }
    var showAccounts by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDone by rememberSaveable { mutableStateOf(false) }
    var permissions by remember { mutableStateOf(PermissionStatus.read(context)) }
    val snackbarHostState = remember { SnackbarHostState() }
    val connected = mapOf(HOYOLAB to hoyolabState.hasSecret, SKPORT to skportState.hasSecret)
    val accounts = ACCOUNTS.map { it.copy(connected = connected.getValue(it.id)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        permissions = PermissionStatus.read(context)
        viewModel.resync()
    }
    LaunchedEffect(showAccounts, openLink, showSettings) {
        hoyolabViewModel.reload()
        skportViewModel.reload()
    }
    BackHandler(enabled = creating || editingTaskId != null || openLink != null || showAccounts || showSettings || showDone) {
        when {
            creating -> creating = false
            editingTaskId != null -> editingTaskId = null
            openLink != null -> openLink = null
            showAccounts -> showAccounts = false
            showDone -> showDone = false
            else -> showSettings = false
        }
    }

    val screen = Screen(creating, editingTaskId, openLink, showAccounts, showSettings, showDone)
    AnimatedContent(targetState = screen, transitionSpec = { screenTransition() }, label = "screen") { shown ->
        val editingId = shown.editingId
        if (shown.link != null) {
            val linkViewModel = if (shown.link == SKPORT) skportViewModel else hoyolabViewModel
            Scaffold { padding ->
                LinkScreen(linkViewModel, onClose = { openLink = null }, modifier = Modifier.padding(padding))
            }
        } else if (shown.accounts) {
            Scaffold { padding ->
                AccountsScreen(
                    accounts = accounts,
                    onOpen = { openLink = it },
                    onClose = { showAccounts = false },
                    modifier = Modifier.padding(padding),
                )
            }
        } else if (shown.settings) {
            Scaffold { padding ->
                SettingsScreen(
                    snooze = (context.applicationContext as GameNotifApp).container.snoozeSettings,
                    zoneSettings = (context.applicationContext as GameNotifApp).container.zoneSettings,
                    language = (context.applicationContext as GameNotifApp).container.languageSettings,
                    onLanguageSelected = {
                        (context.applicationContext as GameNotifApp).container.setLanguage(it)
                        (context as? Activity)?.recreate()
                    },
                    accountsSummary = accountsSummary(accounts),
                    syncViewModel = syncViewModel,
                    updateViewModel = updateViewModel,
                    onOpenAccounts = { showAccounts = true },
                    onClose = { showSettings = false },
                    modifier = Modifier.padding(padding),
                )
            }
        } else if (shown.done && editingId == null) {
            Scaffold { padding ->
                DoneRoute(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                    onEdit = { editingTaskId = it },
                    onClose = { showDone = false },
                    modifier = Modifier.padding(padding),
                )
            }
        } else if (shown.creating) {
            CreateRoute(viewModel, snackbarHostState, onDone = { creating = false })
        } else if (editingId != null) {
            EditRoute(
                viewModel = viewModel,
                taskId = editingId,
                snackbarHostState = snackbarHostState,
                links = listOf(hoyolabViewModel.editLink(hoyolabState), skportViewModel.editLink(skportState)),
                onSaved = { editingTaskId = null },
                onClose = { if (editingTaskId == editingId) editingTaskId = null },
            )
        } else {
            HomeRoute(
                viewModel = viewModel,
                updateViewModel = updateViewModel,
                permissions = permissions,
                snackbarHostState = snackbarHostState,
                onPermissionsChanged = { permissions = PermissionStatus.read(context) },
                onOpenSettings = { showSettings = true },
                onOpenAccounts = { showAccounts = true },
                onOpenDone = { showDone = true },
                onCreate = { creating = true },
                onEdit = { editingTaskId = it },
            )
        }
    }
}
