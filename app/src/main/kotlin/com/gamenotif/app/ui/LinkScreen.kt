// Optional account link (HoYoLAB, SKPORT): the user pastes a credential so recharge reminders start from the real in-game value.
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
fun LinkScreen(viewModel: LinkViewModel, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val texts = viewModel.texts
    // Deliberately not saveable: pasted credentials should not land in the saved instance state bundle.
    var paste by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.reload() }
    BackHandler(onBack = onClose)

    Column(modifier) {
        TopAppBar(
            windowInsets = WindowInsets(0),
            title = { Text(texts.title) },
            navigationIcon = {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
            },
        )
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(texts.toggle, Modifier.weight(1f))
                Switch(checked = state.enabled, onCheckedChange = viewModel::setEnabled)
            }
            Text(texts.description, style = MaterialTheme.typography.bodyMedium)
            Text(texts.notice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            OutlinedTextField(
                value = paste,
                onValueChange = {
                    paste = it
                    pasteError = false
                },
                label = { Text(if (state.hasSecret) texts.replaceLabel else texts.secretLabel) },
                isError = pasteError,
                supportingText = { if (pasteError) Text(texts.pasteError) },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = {
                if (viewModel.saveSecret(paste)) paste = "" else pasteError = true
            }, enabled = paste.isNotBlank()) { Text(texts.save) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = viewModel::testConnection, enabled = state.hasSecret && !state.busy) { Text("Test connection") }
                OutlinedButton(onClick = { viewModel.syncNow() }, enabled = state.enabled && state.hasSecret && !state.busy) {
                    Text(texts.sync)
                }
            }
            OutlinedButton(onClick = viewModel::removeSecret, enabled = state.hasSecret) { Text(texts.remove) }
            Text(if (state.hasSecret) texts.stored else texts.none, style = MaterialTheme.typography.bodyMedium)
            if (state.busy) Text(texts.busy)
            if (state.lastSyncAt > 0) Text("Last sync: ${formatLastSync(state.lastSyncAt)}")
            if (state.status.isNotEmpty()) Text(state.status)
        }
    }
}

private fun formatLastSync(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).format(LAST_SYNC_FORMAT)
