// Inverse of TaskForm.toParams, so the edit screen starts from the stored reminder.
package com.gamenotif.app.ui

import com.gamenotif.core.NextFire
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun Task.toForm(now: Instant): TaskForm {
    val base = TaskForm(name = name, game = game, type = TaskType.of(params), preAlertMinutes = params.preAlerts.map { it.toMinutes() })
    return when (val p = params) {
        is TaskParams.Reset -> base.copy(resetTime = p.time.format(HOUR_MINUTE), resetZone = p.zone.id)
        is TaskParams.Cooldown -> base.copy(
            cooldownHours = p.duration.toHours().toString(),
            cooldownMinutes = (p.duration.toMinutes() % 60).toString(),
        )
        is TaskParams.Deadline -> {
            val local = p.deadline.atZone(ZoneId.systemDefault())
            val extra = p.alertsBefore.filter { it !in TaskParams.Deadline.DEFAULT_ALERTS }
            base.copy(
                deadlineDate = local.toLocalDate().toString(),
                deadlineTime = local.format(HOUR_MINUTE),
                preAlertMinutes = extra.map { it.toMinutes() },
            )
        }
        // The live value is what the card shows, so that is what the user corrects; saving restarts the clock from it.
        is TaskParams.Recharge -> base.copy(
            rechargeCap = p.cap.toString(),
            rechargeSecondsPerUnit = p.secondsPerUnit.toString(),
            rechargeCurrent = NextFire.rechargeValueAt(p, now).toString(),
            rechargeTarget = p.target.toString(),
        )
    }
}
