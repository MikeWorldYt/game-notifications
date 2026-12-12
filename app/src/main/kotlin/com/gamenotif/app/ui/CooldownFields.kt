// Cooldown inputs: duration presets as chips, with hours and minutes fields for custom values.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val PRESET_HOURS = listOf(1, 3, 6, 12, 24)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CooldownFields(form: TaskForm, onChange: (TaskForm) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier) {
        PRESET_HOURS.forEach { hours ->
            FilterChip(
                selected = form.cooldownHours.trim() == hours.toString() && (form.cooldownMinutes.trim().toIntOrNull() ?: 0) == 0,
                onClick = { onChange(form.copy(cooldownHours = hours.toString(), cooldownMinutes = "")) },
                label = { Text("${hours}h") },
            )
        }
    }
    val zeroError = form.cooldownZeroError()
    NumberField("Hours", form.cooldownHours, ruleError = zeroError) { onChange(form.copy(cooldownHours = it)) }
    NumberField("Minutes", form.cooldownMinutes, ruleError = zeroError) { onChange(form.copy(cooldownMinutes = it)) }
}
