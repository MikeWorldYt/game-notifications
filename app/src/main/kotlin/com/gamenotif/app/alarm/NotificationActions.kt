// Handles the Claimed and Snooze buttons of a reminder and the snooze alarms they create.
package com.gamenotif.app.alarm

import android.util.Log
import com.gamenotif.app.data.QuietHours
import com.gamenotif.app.data.TaskRepository
import com.gamenotif.core.TaskState
import java.time.Duration
import java.time.Instant

class NotificationActions(
    private val repository: TaskRepository,
    private val scheduler: AlarmScheduler,
    private val notifier: Notifier,
    private val snoozes: SnoozeStore,
    private val quietHours: QuietHours,
) {
    suspend fun onClaimed(taskId: String, now: Instant, rechargeValue: Long = 0) {
        notifier.cancel(taskId)
        clearSnooze(taskId)
        val task = repository.get(taskId)
        if (task == null || task.deleted) {
            Log.w(TAG, "Claim for unknown or deleted task $taskId")
            return
        }
        repository.claim(task, now, rechargeValue)
    }

    fun onReopened(taskId: String) {
        notifier.cancel(taskId)
        clearSnooze(taskId)
    }

    fun onSnooze(taskId: String, now: Instant, duration: Duration) {
        notifier.cancel(taskId)
        val at = now.plus(duration)
        snoozes.put(taskId, at)
        scheduler.scheduleSnooze(taskId, at)
    }

    // Inside quiet hours the snooze stays stored and its alarm is re-armed at the window end.
    suspend fun onSnoozeDue(taskId: String, now: Instant) {
        if (quietHours.window.contains(now)) {
            scheduler.scheduleSnooze(taskId, now)
            return
        }
        snoozes.remove(taskId)
        val task = repository.get(taskId)
        if (task == null || task.deleted || task.state == TaskState.COMPLETED) return
        notifier.show(task)
    }

    suspend fun restoreSnoozes(now: Instant) {
        snoozes.all().forEach { (id, at) ->
            if (at.isAfter(now)) scheduler.scheduleSnooze(id, at) else onSnoozeDue(id, now)
        }
    }

    private fun clearSnooze(taskId: String) {
        snoozes.remove(taskId)
        scheduler.cancelSnooze(taskId)
    }

    private companion object {
        const val TAG = "NotificationActions"
    }
}
