// Daily-reset inputs: picked time and zone plus the matching time on this phone.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun ResetFields(form: TaskForm, onChange: (TaskForm) -> Unit) {
    var pickingTime by remember { mutableStateOf(false) }
    var pickingZone by remember { mutableStateOf(false) }

    PickerField("Reset time (24 h)", form.resetTime, error = timeError(form.resetTime)) { pickingTime = true }
    PickerField(
        label = "Time zone",
        value = zoneLabel(form.resetZone),
        error = zoneError(form.resetZone),
        supporting = localEquivalent(form.resetTime, form.resetZone),
    ) { pickingZone = true }

    if (pickingTime) {
        TimeSelectDialog(
            initial = parseTimeOrNull(form.resetTime),
            onDismiss = { pickingTime = false },
            onConfirm = {
                onChange(form.copy(resetTime = it.format(HOUR_MINUTE)))
                pickingTime = false
            },
        )
    }
    if (pickingZone) {
        ZoneSelectDialog(
            onDismiss = { pickingZone = false },
            onSelect = {
                onChange(form.copy(resetZone = it))
                pickingZone = false
            },
        )
    }
}

private fun localEquivalent(rawTime: String, rawZone: String): String? {
    val time = parseTimeOrNull(rawTime) ?: return null
    if (zoneError(rawZone) != null || rawZone.isBlank()) return null
    val zone = ZoneId.of(rawZone.trim())
    val today = LocalDate.now(zone)
    val local = today.atTime(time).atZone(zone).withZoneSameInstant(ZoneId.systemDefault())
    val dayShift = when {
        local.toLocalDate().isAfter(today) -> " (next day)"
        local.toLocalDate().isBefore(today) -> " (previous day)"
        else -> ""
    }
    return "= ${local.format(HOUR_MINUTE)} your time$dayShift"
}
