// Advanced, collapsed-by-default group for the optional self-hosted backup server; the only settings that need an explicit Save.
package com.gamenotif.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ServerSyncSection(viewModel: SyncSettingsViewModel) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var configured by remember { mutableStateOf(viewModel.isConfigured) }

    SettingsSection("Advanced") {
        ListItem(
            modifier = SettingsRowModifier.clickable { expanded = !expanded },
            headlineContent = { Text("Sync with your own server") },
            supportingContent = { Text(if (configured) "On" else "Off") },
            trailingContent = {
                Icon(
                    if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                )
            },
        )
        if (expanded) ServerSyncFields(viewModel, onSaved = { configured = viewModel.isConfigured })
    }
}

@Composable
private fun ServerSyncFields(viewModel: SyncSettingsViewModel, onSaved: () -> Unit) {
    var url by remember { mutableStateOf(viewModel.syncBaseUrl) }
    var token by remember { mutableStateOf(viewModel.syncToken) }
    var showToken by remember { mutableStateOf(false) }
    val status by viewModel.syncStatus.collectAsStateWithLifecycle()
    val lastSyncAt = remember(status) { viewModel.lastSyncAt }
    val shownStatus = status.ifEmpty { "Last sync: ${if (lastSyncAt > 0) settingsTimeText(lastSyncAt) else "never"}" }

    fun save() {
        viewModel.saveSyncSettings(url, token)
        onSaved()
    }

    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Optional. Connect your own GameNotif server to back up reminders. The app works fully offline without it.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Server address") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = token,
            onValueChange = { token = it },
            label = { Text("Access key") },
            singleLine = true,
            visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = { TextButton(onClick = { showToken = !showToken }) { Text(if (showToken) "Hide" else "Show") } },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(shownStatus, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            OutlinedButton(onClick = {
                save()
                viewModel.syncNow()
            }) { Text("Sync now") }
            Button(onClick = { save() }) { Text("Save") }
        }
    }
}
