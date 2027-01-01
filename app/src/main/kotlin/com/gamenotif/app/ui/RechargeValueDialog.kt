// Asks how much of a recharge meter is left when the user marks it done, since players rarely spend all of it.
package com.gamenotif.app.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.gamenotif.app.R

@Composable
fun RechargeValueDialog(
    name: String,
    initial: Long,
    cap: Long,
    onDone: (Long) -> Unit,
    onCancel: () -> Unit,
) {
    var text by remember { mutableStateOf(initial.toString()) }
    val value = text.toLongOrNull()?.takeIf { it in 0..cap }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.recharge_dialog_title, name)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter(Char::isDigit) },
                label = { Text(stringResource(R.string.field_current_value)) },
                supportingText = { Text(stringResource(if (value == null) R.string.recharge_dialog_invalid else R.string.recharge_dialog_range, cap)) },
                isError = value == null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(onClick = { value?.let(onDone) }, enabled = value != null) { Text(stringResource(R.string.action_done)) }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) } },
    )
}
