// Full-screen settings reached from the home gear; every value saves as soon as it changes.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamenotif.app.data.SnoozeSettings
import com.gamenotif.app.data.ZoneSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    snooze: SnoozeSettings,
    zoneSettings: ZoneSettings,
    accountsSummary: String,
    syncViewModel: SyncSettingsViewModel,
    updateViewModel: UpdateViewModel,
    onOpenAccounts: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onClose)
    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text("Settings") },
            navigationIcon = {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            },
        )
        Column(Modifier.verticalScroll(rememberScrollState())) {
            NotificationSettingsSection(snooze)
            ZoneSettingsSection(zoneSettings)
            SettingsSection("Accounts") {
                SettingsNavRow("Game accounts", accountsSummary, onOpenAccounts, chevron = true)
            }
            UpdateSettingsSection(updateViewModel)
            ServerSyncSection(syncViewModel)
            SettingsSection("About") {
                ListItem(
                    modifier = SettingsRowModifier,
                    headlineContent = { Text("GameNotif") },
                    supportingContent = { Text("Version ${updateViewModel.installedVersion}") },
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
