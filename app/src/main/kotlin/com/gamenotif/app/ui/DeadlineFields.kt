// Deadline inputs: date and time pickers plus a preview of the moment and alerts that will fire.
package com.gamenotif.app.ui

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.gamenotif.core.TaskParams
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val SHOWN_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.getDefault())
private val SHOWN_MOMENT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM HH:mm", Locale.getDefault())
private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineFields(form: TaskForm, onChange: (TaskForm) -> Unit) {
    var pickingDate by remember { mutableStateOf(false) }
    var pickingTime by remember { mutableStateOf(false) }
    val date = parseDateOrNull(form.deadlineDate)
    val moment = deadlineMoment(form)
    val inPast = moment != null && !moment.isAfter(Instant.now())

    val pastError = "Deadline is in the past".takeIf { inPast }
    PickerField(
        "Date",
        date?.format(SHOWN_DATE) ?: form.deadlineDate,
        error = dateError(form.deadlineDate) ?: pastError,
    ) { pickingDate = true }
    PickerField("Time (24 h)", form.deadlineTime, error = timeError(form.deadlineTime) ?: pastError) {
        pickingTime = true
    }
    if (moment != null && !inPast) {
        Text("Deadline: ${moment.format()}")
        val lead = java.time.Duration.ofMinutes(form.preAlertMinutes)
        val alerts = TaskParams.Deadline.DEFAULT_ALERTS.let { if (lead.isZero || lead in it) it else it + lead }
        Text("Alerts: " + alerts.joinToString(", ") { moment.minus(it).format() })
    }

    if (pickingDate) {
        val today = LocalDate.now()
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (date ?: today.plusDays(1)).toUtcMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= today.toUtcMillis()
            },
        )
        DatePickerDialog(
            onDismissRequest = { pickingDate = false },
            confirmButton = {
                TextButton(
                    enabled = state.selectedDateMillis != null,
                    onClick = {
                        state.selectedDateMillis?.let {
                            onChange(form.copy(deadlineDate = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString()))
                        }
                        pickingDate = false
                    },
                ) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickingDate = false }) { Text("Cancel") } },
        ) { DatePicker(state = state) }
    }
    if (pickingTime) {
        TimeSelectDialog(
            initial = parseTimeOrNull(form.deadlineTime),
            onDismiss = { pickingTime = false },
            onConfirm = {
                onChange(form.copy(deadlineTime = it.format(HOUR_MINUTE)))
                pickingTime = false
            },
        )
    }
}

// Same zone rule as TaskForm.toParams: the phone's zone.
private fun deadlineMoment(form: TaskForm): Instant? = try {
    val date = LocalDate.parse(form.deadlineDate.trim())
    val time = parseTimeOrNull(form.deadlineTime)
    time?.let { date.atTime(it).atZone(ZoneId.systemDefault()).toInstant() }
} catch (e: DateTimeException) {
    null
}

private fun parseDateOrNull(raw: String): LocalDate? = try {
    LocalDate.parse(raw.trim())
} catch (e: DateTimeParseException) {
    null
}

// DatePicker works in UTC midnight millis, regardless of the device zone.
private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Instant.format(): String = atZone(ZoneId.systemDefault()).format(SHOWN_MOMENT)
