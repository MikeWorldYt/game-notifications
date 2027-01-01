// Inline field checks and the save gate; blank fields block Save and are flagged only once touched.
package com.gamenotif.app.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.gamenotif.app.R
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskType
import java.time.DateTimeException
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

val AVAILABLE_ZONES: List<String> by lazy { ZoneId.getAvailableZoneIds().sorted() }

sealed interface FormCheck {
    data class Valid(val params: TaskParams) : FormCheck
    data class Invalid(val message: String) : FormCheck
}

fun parseTimeOrNull(raw: String): LocalTime? = try {
    LocalTime.parse(raw.trim())
} catch (e: DateTimeParseException) {
    null
}

@StringRes
fun timeError(raw: String): Int? =
    if (raw.isBlank() || parseTimeOrNull(raw) != null) null else R.string.error_time_format

@StringRes
fun zoneError(raw: String): Int? =
    if (raw.isBlank() || raw.trim() in AVAILABLE_ZONES) null else R.string.error_unknown_zone

@Composable
fun requiredError(label: String, raw: String, required: Boolean, touched: Boolean): String? =
    if (required && touched && raw.isBlank()) stringResource(R.string.error_required, label) else null

@StringRes
fun dateError(raw: String): Int? = try {
    if (raw.isNotBlank()) LocalDate.parse(raw.trim())
    null
} catch (e: DateTimeParseException) {
    R.string.error_date_format
}

@StringRes
fun wholeNumberError(raw: String): Int? =
    if (raw.isBlank() || (raw.trim().toLongOrNull() ?: -1) >= 0) null else R.string.error_whole_number

@StringRes
fun targetError(raw: String): Int? {
    val value = raw.trim()
    if (value.isEmpty()) return null
    val ok = if (value.endsWith("%")) {
        value.dropLast(1).trim().toIntOrNull() in 0..100
    } else {
        (value.toLongOrNull() ?: -1) >= 0
    }
    return if (ok) null else R.string.error_target_format
}

@StringRes
fun TaskForm.capError(): Int? =
    if (rechargeCap.trim().toLongOrNull() == 0L) R.string.error_cap_zero else null

@StringRes
fun TaskForm.secondsPerUnitError(): Int? =
    if (rechargeSecondsPerUnit.trim().toLongOrNull() == 0L) R.string.error_seconds_zero else null

@StringRes
fun TaskForm.currentError(): Int? {
    val cap = rechargeCap.trim().toLongOrNull() ?: return null
    val current = rechargeCurrent.trim().toLongOrNull() ?: return null
    return if (current > cap) R.string.error_current_range else null
}

@StringRes
fun TaskForm.targetRangeError(): Int? {
    val cap = rechargeCap.trim().toLongOrNull() ?: return null
    val target = rechargeTarget.trim().toLongOrNull() ?: return null
    return if (target > cap) R.string.error_target_range else null
}

@StringRes
fun TaskForm.cooldownZeroError(): Int? {
    if (wholeNumberError(cooldownHours) != null || wholeNumberError(cooldownMinutes) != null) return null
    val total = (cooldownHours.trim().toLongOrNull() ?: 0) * 60 + (cooldownMinutes.trim().toLongOrNull() ?: 0)
    return if (total == 0L) R.string.error_cooldown_zero else null
}

fun TaskForm.check(now: Instant): FormCheck {
    missingField()?.let { return FormCheck.Invalid("$it is required") }
    if (fieldErrors().any { it != null }) return FormCheck.Invalid("Fix the highlighted fields")
    return try {
        FormCheck.Valid(toParams(now))
    } catch (e: IllegalArgumentException) {
        FormCheck.Invalid(e.message ?: "Invalid number")
    } catch (e: DateTimeException) {
        FormCheck.Invalid(e.message ?: "Invalid date, time or zone")
    } catch (e: ArithmeticException) {
        FormCheck.Invalid("Number is too large")
    }
}

private fun TaskForm.missingField(): String? = when (type) {
    TaskType.RESET -> listOf("Reset time" to resetTime, "Time zone" to resetZone)
    TaskType.COOLDOWN -> emptyList()
    TaskType.DEADLINE -> listOf("Date" to deadlineDate, "Time" to deadlineTime)
    TaskType.RECHARGE -> listOf(
        "Current value" to rechargeCurrent,
        "Remind me at" to rechargeTarget,
        "Maximum capacity" to rechargeCap,
        "Seconds per unit" to rechargeSecondsPerUnit,
    )
}.plus("Title" to name).firstOrNull { it.second.isBlank() }?.first

private fun TaskForm.fieldErrors(): List<Int?> = when (type) {
    TaskType.RESET -> listOf(timeError(resetTime), zoneError(resetZone))
    TaskType.COOLDOWN -> listOf(wholeNumberError(cooldownHours), wholeNumberError(cooldownMinutes))
    TaskType.DEADLINE -> listOf(dateError(deadlineDate), timeError(deadlineTime))
    TaskType.RECHARGE -> listOf(
        wholeNumberError(rechargeCap),
        wholeNumberError(rechargeSecondsPerUnit),
        wholeNumberError(rechargeCurrent),
        targetError(rechargeTarget),
    )
}
