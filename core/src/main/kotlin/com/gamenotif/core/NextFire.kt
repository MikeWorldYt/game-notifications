// Single entry point that resolves any task type to its next fire instant.
package com.gamenotif.core

import java.time.Duration
import java.time.Instant

object NextFire {
    fun compute(task: Task, now: Instant): Instant? {
        if (task.deleted || task.state == TaskState.COMPLETED) return null
        return when (val p = task.params) {
            is TaskParams.Reset -> resetNext(p, now)
            is TaskParams.Cooldown -> cooldownNext(p, task.lastCompletedAt)
            is TaskParams.Deadline -> deadlineNext(p, now)
            is TaskParams.Recharge -> rechargeNext(p)
        }
    }

    // Only the next one is returned; the caller asks again after it fires.
    fun preAlertAt(task: Task, after: Instant): Instant? {
        val fireAt = task.nextFireAt ?: return null
        return task.params.preAlerts
            .filter { it > Duration.ZERO }
            .map { fireAt.minus(it) }
            .filter { it.isAfter(after) }
            .minOrNull()
    }

    fun resetNext(p: TaskParams.Reset, now: Instant): Instant {
        val zoned = now.atZone(p.zone)
        val today = zoned.toLocalDate().atTime(p.time).atZone(p.zone)
        val next = if (today.toInstant().isAfter(now)) today else zoned.toLocalDate().plusDays(1).atTime(p.time).atZone(p.zone)
        return next.toInstant()
    }

    fun cooldownNext(p: TaskParams.Cooldown, lastCompletedAt: Instant?): Instant? =
        lastCompletedAt?.plus(p.duration)

    fun deadlineNext(p: TaskParams.Deadline, now: Instant): Instant? =
        p.alertsBefore
            .map { p.deadline.minus(it) }
            .filter { it.isAfter(now) }
            .minOrNull()

    fun rechargeNext(p: TaskParams.Recharge): Instant {
        require(p.target in 0..p.cap) { "target must be within 0..cap" }
        val missing = (p.target - p.current).coerceAtLeast(0)
        return p.currentAt.plus(Duration.ofSeconds(missing * p.secondsPerUnit))
    }

    fun rechargeValueAt(p: TaskParams.Recharge, at: Instant): Long {
        val elapsed = Duration.between(p.currentAt, at).seconds.coerceAtLeast(0)
        return (p.current + elapsed / p.secondsPerUnit).coerceAtMost(p.cap)
    }

    fun targetFromPercent(cap: Long, percent: Int): Long {
        require(percent in 0..100) { "percent must be within 0..100" }
        return cap * percent / 100
    }
}
