// Snooze length picker shown in the settings dialog; saved as soon as it changes.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gamenotif.app.data.SnoozeSettings

private val SNOOZE_PRESETS = listOf(5L, 10L, 15L, 30L)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SnoozeSettingsSection(settings: SnoozeSettings) {
    var minutes by remember { mutableStateOf(settings.minutes) }
    var text by remember { mutableStateOf(minutes.takeIf { it !in SNOOZE_PRESETS }?.toString().orEmpty()) }

    fun save(value: Long) {
        settings.minutes = value
        minutes = settings.minutes
    }

    Text("Snooze length")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SNOOZE_PRESETS.forEach { preset ->
            FilterChip(
                selected = minutes == preset,
                onClick = {
                    text = ""
                    save(preset)
                },
                label = { Text("$preset min") },
            )
        }
    }
    OutlinedTextField(
        value = text,
        onValueChange = { input ->
            text = input.filter(Char::isDigit).take(3)
            text.toLongOrNull()?.let(::save)
        },
        label = { Text("Custom (${SnoozeSettings.MIN_MINUTES}-${SnoozeSettings.MAX_MINUTES} min)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
