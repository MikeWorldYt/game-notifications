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
import androidx.compose.ui.text.input.KeyboardType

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
        title = { Text("Update $name") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.filter(Char::isDigit) },
                label = { Text("Current value") },
                supportingText = { Text(if (value == null) "Enter a value between 0 and $cap" else "Between 0 and $cap") },
                isError = value == null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
        },
        confirmButton = {
            TextButton(onClick = { value?.let(onDone) }, enabled = value != null) { Text("Done") }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } },
    )
}
