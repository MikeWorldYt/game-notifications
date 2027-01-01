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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.data.AppLanguage
import com.gamenotif.app.data.LanguageSettings
import com.gamenotif.app.data.SnoozeSettings
import com.gamenotif.app.data.ZoneSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    snooze: SnoozeSettings,
    zoneSettings: ZoneSettings,
    language: LanguageSettings,
    onLanguageSelected: (AppLanguage) -> Unit,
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
            title = { Text(stringResource(R.string.settings_title)) },
            navigationIcon = {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
            },
        )
        Column(Modifier.verticalScroll(rememberScrollState())) {
            NotificationSettingsSection(snooze)
            ZoneSettingsSection(zoneSettings)
            LanguageSettingsSection(language, onLanguageSelected)
            SettingsSection(stringResource(R.string.settings_accounts)) {
                SettingsNavRow(stringResource(R.string.settings_game_accounts), accountsSummary, onOpenAccounts, chevron = true)
            }
            UpdateSettingsSection(updateViewModel)
            ServerSyncSection(syncViewModel)
            SettingsSection(stringResource(R.string.settings_about)) {
                ListItem(
                    modifier = SettingsRowModifier,
                    headlineContent = { Text("GameNotif") },
                    supportingContent = { Text(stringResource(R.string.settings_version, updateViewModel.installedVersion)) },
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
