// Inline field checks and the save gate; blank fields block Save and are flagged only once touched.
package com.gamenotif.app.ui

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

fun timeError(raw: String): String? =
    if (raw.isBlank() || parseTimeOrNull(raw) != null) null else "Use HH:mm, e.g. 06:00"

fun zoneError(raw: String): String? =
    if (raw.isBlank() || raw.trim() in AVAILABLE_ZONES) null else "Unknown time zone"

fun requiredError(label: String, raw: String, required: Boolean, touched: Boolean): String? =
    if (required && touched && raw.isBlank()) "$label is required" else null

fun dateError(raw: String): String? = try {
    if (raw.isNotBlank()) LocalDate.parse(raw.trim())
    null
} catch (e: DateTimeParseException) {
    "Use yyyy-MM-dd, e.g. 2026-12-31"
}

fun wholeNumberError(raw: String): String? =
    if (raw.isBlank() || (raw.trim().toLongOrNull() ?: -1) >= 0) null else "Enter a whole number"

fun targetError(raw: String): String? {
    val value = raw.trim()
    if (value.isEmpty()) return null
    val ok = if (value.endsWith("%")) {
        value.dropLast(1).trim().toIntOrNull() in 0..100
    } else {
        (value.toLongOrNull() ?: -1) >= 0
    }
    return if (ok) null else "Use an amount (9600) or a percent (80%)"
}

fun TaskForm.capError(): String? =
    if (rechargeCap.trim().toLongOrNull() == 0L) "Maximum capacity must be greater than zero" else null

fun TaskForm.secondsPerUnitError(): String? =
    if (rechargeSecondsPerUnit.trim().toLongOrNull() == 0L) "Seconds per unit must be greater than zero" else null

fun TaskForm.currentError(): String? {
    val cap = rechargeCap.trim().toLongOrNull() ?: return null
    val current = rechargeCurrent.trim().toLongOrNull() ?: return null
    return if (current > cap) "Current value must be between 0 and the maximum capacity" else null
}

fun TaskForm.targetRangeError(): String? {
    val cap = rechargeCap.trim().toLongOrNull() ?: return null
    val target = rechargeTarget.trim().toLongOrNull() ?: return null
    return if (target > cap) "Remind me at must be between 0 and the maximum capacity" else null
}

fun TaskForm.cooldownZeroError(): String? {
    if (wholeNumberError(cooldownHours) != null || wholeNumberError(cooldownMinutes) != null) return null
    val total = (cooldownHours.trim().toLongOrNull() ?: 0) * 60 + (cooldownMinutes.trim().toLongOrNull() ?: 0)
    return if (total == 0L) "Cooldown must be longer than zero" else null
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
}.plus("Name" to name).firstOrNull { it.second.isBlank() }?.first

private fun TaskForm.fieldErrors(): List<String?> = when (type) {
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
