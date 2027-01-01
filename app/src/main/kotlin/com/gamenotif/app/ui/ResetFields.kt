// Custom daily-reset input: the time in the reminder's zone, which comes from Settings, plus the matching time on this phone.
package com.gamenotif.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@Composable
fun ResetFields(form: TaskForm, onChange: (TaskForm) -> Unit) {
    var pickingTime by remember { mutableStateOf(false) }

    PickerField(
        label = stringResource(R.string.field_reset_time),
        value = form.resetTime,
        error = timeError(form.resetTime)?.let { stringResource(it) },
        supporting = localEquivalent(form.resetTime, form.resetZone),
    ) { pickingTime = true }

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
}

// Only needed when the reminder's zone is not the phone's, since then the entered time is not local time.
@Composable
private fun localEquivalent(rawTime: String, rawZone: String): String? {
    val time = parseTimeOrNull(rawTime) ?: return null
    if (zoneError(rawZone) != null || rawZone.isBlank()) return null
    val zone = ZoneId.of(rawZone.trim())
    if (zone.normalized() == ZoneId.systemDefault().normalized()) return null
    val today = LocalDate.now(zone)
    val local = today.atTime(time).atZone(zone).withZoneSameInstant(ZoneId.systemDefault())
    val wording = when {
        local.toLocalDate().isAfter(today) -> R.string.reset_local_next_day
        local.toLocalDate().isBefore(today) -> R.string.reset_local_previous_day
        else -> R.string.reset_local_same_day
    }
    return stringResource(wording, zoneLabel(zone.id), local.format(HOUR_MINUTE))
}
