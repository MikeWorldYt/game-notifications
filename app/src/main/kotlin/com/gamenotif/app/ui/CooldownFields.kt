// Cooldown inputs: duration presets as chips, with hours and minutes fields for custom values.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R

private val PRESET_HOURS = listOf(1, 3, 6, 12, 24)

@Composable
fun CooldownFields(form: TaskForm, onChange: (TaskForm) -> Unit) {
    ChipRow {
        PRESET_HOURS.forEach { hours ->
            ToggleChip(
                label = stringResource(R.string.time_hours_chip, hours),
                selected = form.cooldownHours.trim() == hours.toString() && (form.cooldownMinutes.trim().toIntOrNull() ?: 0) == 0,
                onClick = { onChange(form.copy(cooldownHours = hours.toString(), cooldownMinutes = "")) },
                modifier = Modifier.weight(1f),
            )
        }
    }
    val zeroError = form.cooldownZeroError()?.let { stringResource(it) }
    NumberField(stringResource(R.string.field_hours), form.cooldownHours, ruleError = zeroError) { onChange(form.copy(cooldownHours = it)) }
    NumberField(stringResource(R.string.field_minutes), form.cooldownMinutes, ruleError = zeroError) { onChange(form.copy(cooldownMinutes = it)) }
}
