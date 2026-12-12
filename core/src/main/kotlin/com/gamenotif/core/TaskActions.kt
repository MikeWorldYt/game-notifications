// State transitions of a task, written once so app and server agree on the resulting row.
package com.gamenotif.core

import java.time.Instant

object TaskActions {
    fun claim(task: Task, now: Instant): Task {
        require(!task.deleted) { "Cannot claim deleted task ${task.id}" }
        val claimed = task.copy(lastCompletedAt = now, updatedAt = now, state = TaskState.ACTIVE)
        return when (val p = task.params) {
            is TaskParams.Deadline -> claimed.copy(state = TaskState.COMPLETED, nextFireAt = null)
            is TaskParams.Recharge -> schedule(claimed.copy(params = p.copy(current = 0, currentAt = now)), now)
            is TaskParams.Cooldown, is TaskParams.Reset -> schedule(claimed, now)
        }
    }

    // A task with nothing left to fire after `at` waits for the user instead of re-firing.
    fun schedule(task: Task, at: Instant): Task {
        val next = NextFire.compute(task, at)?.takeIf { it.isAfter(at) }
        return task.copy(state = if (next != null) TaskState.ACTIVE else TaskState.WAITING, nextFireAt = next)
    }
}
