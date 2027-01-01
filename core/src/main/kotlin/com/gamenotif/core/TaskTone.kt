// Urgency tone of a task card, computed once so every screen colours the same task the same way.
package com.gamenotif.core

import java.time.Duration
import java.time.Instant

enum class TaskTone {
    UPCOMING, NEAR, OVERDUE, DONE, COMPLETED;

    companion object {
        // A recurring task shows DONE only during the short grace after its check; then it is the next cycle's card.
        fun of(task: Task, now: Instant, inGrace: Boolean): TaskTone {
            if (task.state == TaskState.COMPLETED) return COMPLETED
            if (inGrace && TaskCycle.isDone(task, now)) return DONE
            return when (val p = task.params) {
                is TaskParams.Recharge -> recharge(task, p, now)
                is TaskParams.Deadline -> deadline(task, p, now)
                else -> timed(task, now)
            }
        }

        private fun recharge(task: Task, p: TaskParams.Recharge, now: Instant): TaskTone {
            val value = NextFire.rechargeValueAt(p, now)
            return when {
                value >= p.cap -> OVERDUE
                value >= p.target -> NEAR
                inLeadWindow(task.nextFireAt, p.preAlerts, now) -> NEAR
                else -> UPCOMING
            }
        }

        private fun deadline(task: Task, p: TaskParams.Deadline, now: Instant): TaskTone {
            if (!p.deadline.isAfter(now)) return OVERDUE
            if (task.state == TaskState.WAITING) return NEAR
            val firstAlert = p.alertsBefore.maxOrNull() ?: return UPCOMING
            return if (now >= p.deadline.minus(firstAlert)) NEAR else UPCOMING
        }

        private fun timed(task: Task, now: Instant): TaskTone {
            val at = task.nextFireAt
            return when {
                at != null && !at.isAfter(now) -> OVERDUE
                task.state == TaskState.WAITING -> NEAR
                inLeadWindow(at, task.params.preAlerts, now) -> NEAR
                else -> UPCOMING
            }
        }

        private fun inLeadWindow(at: Instant?, leads: List<Duration>, now: Instant): Boolean {
            val longest = leads.maxOrNull() ?: return false
            return at != null && longest > Duration.ZERO && now >= at.minus(longest)
        }
    }
}
