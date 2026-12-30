// Raw create-screen input, turned into validated core params on save.
package com.gamenotif.app.ui

import com.gamenotif.core.NextFire
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskType
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class TaskForm(
    val name: String = "",
    val game: String = "",
    val type: TaskType = TaskType.RESET,
    val resetTime: String = "",
    val resetZone: String = ZoneId.systemDefault().id,
    val cooldownHours: String = "",
    val cooldownMinutes: String = "",
    val deadlineDate: String = "",
    val deadlineTime: String = "",
    val rechargeCap: String = "",
    val rechargeSecondsPerUnit: String = "",
    val rechargeCurrent: String = "",
    val rechargeTarget: String = "",
    val preAlertMinutes: Long = DEFAULT_PRE_ALERT_MINUTES,
) {
    fun toParams(now: Instant): TaskParams = when (type) {
        TaskType.RESET -> TaskParams.Reset(
            LocalTime.parse(resetTime.trim()),
            ZoneId.of(resetZone.trim()),
            Duration.ofMinutes(preAlertMinutes),
        )
        TaskType.COOLDOWN -> {
            val duration = Duration.ofHours(cooldownHours.toLongOrZero())
                .plusMinutes(cooldownMinutes.toLongOrZero())
            require(duration > Duration.ZERO) { "Cooldown must be longer than zero" }
            TaskParams.Cooldown(duration, Duration.ofMinutes(preAlertMinutes))
        }
        TaskType.DEADLINE -> {
            // Entered in the phone's zone, stored as a UTC instant.
            val deadline = LocalDate.parse(deadlineDate.trim())
                .atTime(LocalTime.parse(deadlineTime.trim()))
                .atZone(ZoneId.systemDefault())
                .toInstant()
            require(deadline.isAfter(now)) { "Deadline must be in the future" }
            val alerts = TaskParams.Deadline.DEFAULT_ALERTS
            val lead = Duration.ofMinutes(preAlertMinutes)
            TaskParams.Deadline(deadline, if (lead.isZero || lead in alerts) alerts else alerts + lead)
        }
        TaskType.RECHARGE -> rechargeParams(now)
    }

    private fun rechargeParams(now: Instant): TaskParams.Recharge {
        val cap = rechargeCap.trim().toLong()
        val secondsPerUnit = rechargeSecondsPerUnit.trim().toLong()
        val current = rechargeCurrent.trim().toLong()
        val rawTarget = rechargeTarget.trim()
        val target = if (rawTarget.endsWith("%")) {
            NextFire.targetFromPercent(cap, rawTarget.dropLast(1).trim().toInt())
        } else {
            rawTarget.toLong()
        }
        require(cap > 0) { "Maximum capacity must be greater than zero" }
        require(secondsPerUnit > 0) { "Seconds per unit must be greater than zero" }
        require(current in 0..cap) { "Current value must be between 0 and the maximum capacity" }
        require(target in 0..cap) { "Remind me at must be between 0 and the maximum capacity" }
        return TaskParams.Recharge(cap, secondsPerUnit, current, now, target, Duration.ofMinutes(preAlertMinutes))
    }

    private fun String.toLongOrZero(): Long = if (isBlank()) 0 else trim().toLong()
}
