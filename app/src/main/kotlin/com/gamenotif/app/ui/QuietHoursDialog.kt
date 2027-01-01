// Global sleep hours setting: reminders due inside the window wait until it ends.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gamenotif.app.R
import com.gamenotif.app.data.QuietWindow
import java.time.format.DateTimeFormatter

private val QUIET_TIME_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private enum class QuietEdge { START, END }

@Composable
fun QuietHoursDialog(
    onDismiss: () -> Unit,
    onSaved: (QuietWindow) -> Unit = {},
    viewModel: QuietHoursViewModel = viewModel(factory = QuietHoursViewModel.Factory),
) {
    var window by remember { mutableStateOf(viewModel.window) }
    var picking by remember { mutableStateOf<QuietEdge?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_sleep)) },
        text = { QuietHoursContent(window, onChange = { window = it }, onPick = { picking = it }) },
        confirmButton = {
            TextButton(onClick = {
                viewModel.save(window)
                onSaved(window)
                onDismiss()
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )

    picking?.let { edge ->
        TimeSelectDialog(
            initial = if (edge == QuietEdge.START) window.start else window.end,
            onDismiss = { picking = null },
            onConfirm = {
                window = if (edge == QuietEdge.START) window.copy(start = it) else window.copy(end = it)
                picking = null
            },
        )
    }
}

@Composable
private fun QuietHoursContent(window: QuietWindow, onChange: (QuietWindow) -> Unit, onPick: (QuietEdge) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.sleep_silence), Modifier.weight(1f))
            Switch(checked = window.enabled, onCheckedChange = { onChange(window.copy(enabled = it)) })
        }
        if (window.enabled) {
            PickerField(stringResource(R.string.sleep_from), window.start.format(QUIET_TIME_FORMAT)) { onPick(QuietEdge.START) }
            PickerField(
                label = stringResource(R.string.sleep_until),
                value = window.end.format(QUIET_TIME_FORMAT),
                error = if (window.start == window.end) stringResource(R.string.sleep_same) else null,
            ) { onPick(QuietEdge.END) }
            Text(
                stringResource(R.string.sleep_note),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
