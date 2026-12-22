// Tells whether a recurring task was already marked done in its current cycle, from data every row already has.
package com.gamenotif.core

import java.time.Instant

object TaskCycle {
    fun isDone(task: Task, now: Instant): Boolean {
        val last = task.lastCompletedAt ?: return false
        val next = task.nextFireAt ?: return false
        if (task.deleted || task.state != TaskState.ACTIVE || !next.isAfter(now)) return false
        return when (val p = task.params) {
            // The cycle opened at the previous occurrence of the reset time.
            is TaskParams.Reset -> last.isAfter(openedAt(p, next))
            // The next fire is always last + duration, so any scheduled cooldown is running since a claim.
            is TaskParams.Cooldown -> true
            // A claim empties the resource and stamps both times with the same instant.
            is TaskParams.Recharge -> p.currentAt == last
            is TaskParams.Deadline -> false
        }
    }

    fun openedAt(p: TaskParams.Reset, next: Instant): Instant =
        next.atZone(p.zone).toLocalDate().minusDays(1).atTime(p.time).atZone(p.zone).toInstant()
}
