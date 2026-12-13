// Optional HoYoLAB link: the user pastes their cookies so resin and battery reminders start from the real in-game value.
package com.gamenotif.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val LAST_SYNC_FORMAT: DateTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoyolabScreen(viewModel: HoyolabViewModel, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Deliberately not saveable: pasted credentials should not land in the saved instance state bundle.
    var paste by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.reload() }
    BackHandler(onBack = onClose)

    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text("HoYoLAB") },
            navigationIcon = {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            },
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Read resin and Battery Charge from HoYoLAB", Modifier.weight(1f))
                Switch(checked = state.enabled, onCheckedChange = viewModel::setEnabled)
            }
            Text(
                "Corrects Genshin Impact Original Resin and Zenless Zone Zero Battery Charge reminders when the app opens " +
                    "or the connection returns. Read-only: only Real-Time Notes are read.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Your HoYoLAB cookies are account credentials. They are stored encrypted on this phone only and are never " +
                    "synced or sent to the GameNotif server. HoYoverse does not officially endorse third-party tools; use at your own risk.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
            OutlinedTextField(
                value = paste,
                onValueChange = {
                    paste = it
                    pasteError = false
                },
                label = { Text(if (state.hasCookies) "Replace cookies (ltuid_v2, ltoken_v2)" else "Cookies (ltuid_v2, ltoken_v2)") },
                isError = pasteError,
                supportingText = { if (pasteError) Text("Paste must contain ltuid_v2 and ltoken_v2") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = {
                if (viewModel.saveCookies(paste)) paste = "" else pasteError = true
            }, enabled = paste.isNotBlank()) { Text("Save cookies") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = viewModel::testConnection, enabled = state.hasCookies && !state.busy) { Text("Test connection") }
                OutlinedButton(onClick = { viewModel.syncNow() }, enabled = state.enabled && state.hasCookies && !state.busy) {
                    Text("Sync from HoYoLAB")
                }
            }
            OutlinedButton(onClick = viewModel::removeCookies, enabled = state.hasCookies) { Text("Remove cookies") }
            Text(if (state.hasCookies) "Cookies saved on this phone" else "No cookies saved", style = MaterialTheme.typography.bodyMedium)
            if (state.busy) Text("Contacting HoYoLAB...")
            if (state.lastSyncAt > 0) Text("Last sync: ${formatLastSync(state.lastSyncAt)}")
            if (state.status.isNotEmpty()) Text(state.status)
        }
    }
}

private fun formatLastSync(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(LAST_SYNC_FORMAT)
