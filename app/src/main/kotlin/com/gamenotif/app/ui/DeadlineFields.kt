// Deadline inputs: date and time pickers plus a preview of the moment and alerts that will fire.
package com.gamenotif.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.app.l10n.appLocale
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineFields(form: TaskForm, onChange: (TaskForm) -> Unit) {
    val locale = LocalContext.current.appLocale
    val shownDate = remember(locale) { DateTimeFormatter.ofPattern("EEE d MMM yyyy", locale) }
    val shownMoment = remember(locale) { DateTimeFormatter.ofPattern("d MMM HH:mm", locale) }
    fun Instant.shown(): String = atZone(ZoneId.systemDefault()).format(shownMoment)
    var pickingDate by remember { mutableStateOf(false) }
    var pickingTime by remember { mutableStateOf(false) }
    val date = parseDateOrNull(form.deadlineDate)
    val moment = deadlineMoment(form)
    val inPast = moment != null && !moment.isAfter(Instant.now())

    val pastError = if (inPast) stringResource(R.string.error_deadline_past) else null
    PickerField(
        stringResource(R.string.field_date),
        date?.format(shownDate) ?: form.deadlineDate,
        error = dateError(form.deadlineDate)?.let { stringResource(it) } ?: pastError,
    ) { pickingDate = true }
    val timeProblem = timeError(form.deadlineTime)?.let { stringResource(it) } ?: pastError
    PickerField(stringResource(R.string.field_time), form.deadlineTime, error = timeProblem) {
        pickingTime = true
    }
    if (moment != null && !inPast) {
        val alerts = form.deadlineAlerts().sortedDescending()
        Column {
            val style = MaterialTheme.typography.bodySmall
            Text(stringResource(R.string.deadline_preview, moment.shown()), style = style)
            Text(stringResource(R.string.deadline_alerts, alerts.joinToString(", ") { moment.minus(it).shown() }), style = style)
        }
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
                ) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { pickingDate = false }) { Text(stringResource(R.string.action_cancel)) } },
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
