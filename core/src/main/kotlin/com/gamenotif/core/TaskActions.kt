// State transitions of a task, written once so app and server agree on the resulting row.
package com.gamenotif.core

import java.time.Instant

object TaskActions {
    fun claim(task: Task, now: Instant, rechargeValue: Long = 0): Task {
        require(!task.deleted) { "Cannot claim deleted task ${task.id}" }
        val claimed = task.copy(lastCompletedAt = now, updatedAt = now, state = TaskState.ACTIVE)
        return when (val p = task.params) {
            is TaskParams.Deadline -> claimed.copy(state = TaskState.COMPLETED, nextFireAt = null)
            is TaskParams.Recharge -> schedule(claimed.copy(params = p.copy(current = rechargeValue, currentAt = now)), now)
            is TaskParams.Cooldown, is TaskParams.Reset -> schedule(claimed, now)
        }
    }

    // Undoes a done mark whose Undo window is gone: the task waits as if its alert just fired and was not claimed.
    fun reopen(task: Task, now: Instant): Task {
        require(!task.deleted) { "Cannot reopen deleted task ${task.id}" }
        val waiting = task.copy(state = TaskState.WAITING, lastCompletedAt = null, updatedAt = now)
        return when (val p = task.params) {
            is TaskParams.Reset -> waiting.copy(nextFireAt = task.nextFireAt?.let { TaskCycle.openedAt(p, it) } ?: now)
            is TaskParams.Cooldown -> waiting.copy(nextFireAt = now)
            // The claim zeroed the meter and the old value is gone, so the target is restored.
            is TaskParams.Recharge -> waiting.copy(params = p.copy(current = p.target, currentAt = now), nextFireAt = now)
            is TaskParams.Deadline ->
                if (p.deadline.isAfter(now)) waiting.copy(state = TaskState.ACTIVE, nextFireAt = NextFire.deadlineNext(p, now))
                else waiting.copy(nextFireAt = p.deadline)
        }
    }

    // The row and the instant as of its first notification: the earliest pre-alert, else the main alert once fired.
    fun atFirstAlert(task: Task, now: Instant): Pair<Task, Instant> {
        NextFire.preAlertAt(task, now)?.let { return task to it }
        val fireAt = task.nextFireAt ?: return task to now
        return schedule(task, fireAt) to fireAt
    }

    // A task with nothing left to fire after `at` waits for the user instead of re-firing.
    fun schedule(task: Task, at: Instant): Task {
        val next = NextFire.compute(task, at)?.takeIf { it.isAfter(at) }
        return task.copy(state = if (next != null) TaskState.ACTIVE else TaskState.WAITING, nextFireAt = next)
    }
}
