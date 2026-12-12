// Read-only text field that opens a picker, so values come only from valid choices.
package com.gamenotif.app.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun PickerField(
    label: String,
    value: String,
    error: String? = null,
    supporting: String? = null,
    required: Boolean = true,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val currentOnClick by rememberUpdatedState(onClick)
    var touched by remember { mutableStateOf(false) }
    val shownError = error ?: requiredError(label, value, required, touched)
    // A read-only field swallows clicks, so presses are observed through its interaction source.
    LaunchedEffect(interaction) {
        interaction.interactions.collect { if (it is PressInteraction.Release) {
                touched = true
                currentOnClick()
            } }
    }
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        singleLine = true,
        isError = shownError != null,
        supportingText = (shownError ?: supporting)?.let { text -> { Text(text) } },
        interactionSource = interaction,
        modifier = Modifier.fillMaxWidth(),
    )
}
