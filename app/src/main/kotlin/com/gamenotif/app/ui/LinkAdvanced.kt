// Collapsed fallback for users who already have the credential from a desktop browser.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LinkAdvanced(texts: LinkTexts, onSave: (String) -> Boolean) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    // Deliberately not saveable: pasted credentials should not land in the saved instance state bundle.
    var paste by remember { mutableStateOf("") }
    var pasteError by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Hide advanced" else "Advanced: paste manually")
        }
        if (!expanded) return@Column
        OutlinedTextField(
            value = paste,
            onValueChange = {
                paste = it
                pasteError = false
            },
            label = { Text(texts.secretLabel) },
            isError = pasteError,
            supportingText = { if (pasteError) Text(texts.pasteError) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { if (onSave(paste)) paste = "" else pasteError = true }, enabled = paste.isNotBlank()) {
            Text(texts.save)
        }
    }
}
