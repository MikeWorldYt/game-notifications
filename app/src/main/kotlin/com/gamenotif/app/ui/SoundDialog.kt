// Lets the reminder sound come from the system, a phone file or a web link.
package com.gamenotif.app.ui

import android.content.ActivityNotFoundException
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gamenotif.app.R

private const val TAG = "SoundDialog"

@Composable
fun SoundDialog(
    onSystem: () -> Unit,
    onImported: (String) -> Unit,
    onDismiss: () -> Unit,
    viewModel: SoundImportViewModel = viewModel(factory = SoundImportViewModel.Factory),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    var linking by rememberSaveable { mutableStateOf(false) }
    var link by rememberSaveable { mutableStateOf("") }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importFile(uri)
    }
    val busy = state is SoundImport.Busy
    val close = {
        viewModel.reset()
        onDismiss()
    }
    LaunchedEffect(state) {
        val imported = viewModel.consumeResult() ?: return@LaunchedEffect
        onImported(imported)
        close()
    }

    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.sound_picker_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SoundSource(R.string.sound_source_system, !busy) {
                    close()
                    onSystem()
                }
                SoundSource(R.string.sound_source_file, !busy) {
                    linking = false
                    viewModel.reset()
                    try {
                        filePicker.launch(arrayOf("audio/*"))
                    } catch (e: ActivityNotFoundException) {
                        Log.w(TAG, "No file picker on this device", e)
                        Toast.makeText(context, R.string.sound_picker_missing, Toast.LENGTH_SHORT).show()
                    }
                }
                SoundSource(R.string.sound_source_link, !busy) { linking = true }
                if (linking) {
                    OutlinedTextField(
                        value = link,
                        onValueChange = { link = it },
                        label = { Text(stringResource(R.string.sound_link_field)) },
                        placeholder = { Text("https://") },
                        singleLine = true,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                ImportStatus(state)
            }
        },
        confirmButton = {
            if (linking) {
                TextButton(enabled = !busy && link.isNotBlank(), onClick = { viewModel.download(link) }) {
                    Text(stringResource(R.string.sound_download))
                }
            }
        },
        dismissButton = { TextButton(onClick = close) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun SoundSource(label: Int, enabled: Boolean, onClick: () -> Unit) {
    Text(
        stringResource(label),
        color = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.38f),
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick).heightIn(min = 48.dp).wrapContentHeight(),
    )
}

@Composable
private fun ImportStatus(state: SoundImport) {
    when (state) {
        is SoundImport.Busy -> {
            Text(stringResource(R.string.sound_importing), style = MaterialTheme.typography.bodySmall)
            val progress = state.progress
            if (progress == null) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            } else {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            }
        }
        is SoundImport.Failed -> Text(
            state.message.resolve(LocalContext.current),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        SoundImport.Idle, is SoundImport.Done -> Unit
    }
}
