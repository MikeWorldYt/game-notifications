// Snooze length picker: common presets as radio choices, with a free value for anything else.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gamenotif.app.R
import com.gamenotif.app.data.SnoozeSettings

private val SNOOZE_PRESETS = listOf(5L, 10L, 15L, 30L, 60L)

@Composable
fun snoozeText(minutes: Long): String = if (minutes % 60 == 0L) {
    stringResource(R.string.time_hours, (minutes / 60).toInt())
} else {
    stringResource(R.string.time_minutes, minutes.toInt())
}

@Composable
fun SnoozeDialog(initial: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    var custom by remember { mutableStateOf(initial !in SNOOZE_PRESETS) }
    var preset by remember { mutableStateOf(initial.takeIf { it in SNOOZE_PRESETS } ?: SNOOZE_PRESETS.first()) }
    var text by remember { mutableStateOf(if (custom) initial.toString() else "") }
    val customValue = text.toLongOrNull()?.takeIf { it in SnoozeSettings.MIN_MINUTES..SnoozeSettings.MAX_MINUTES }
    val valid = !custom || customValue != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_snooze)) },
        text = {
            Column {
                SNOOZE_PRESETS.forEach { minutes ->
                    RadioRow(snoozeText(minutes), selected = !custom && preset == minutes) {
                        custom = false
                        preset = minutes
                    }
                }
                RadioRow(stringResource(R.string.snooze_custom), selected = custom) { custom = true }
                if (custom) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.filter(Char::isDigit).take(3) },
                        label = { Text(stringResource(R.string.field_minutes)) },
                        suffix = { Text(stringResource(R.string.unit_min)) },
                        singleLine = true,
                        isError = text.isNotEmpty() && customValue == null,
                        supportingText = {
                            Text(stringResource(R.string.snooze_range, SnoozeSettings.MIN_MINUTES, SnoozeSettings.MAX_MINUTES))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { onConfirm(customValue.takeIf { custom } ?: preset) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected, role = Role.RadioButton, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, Modifier.padding(start = 12.dp))
    }
}
