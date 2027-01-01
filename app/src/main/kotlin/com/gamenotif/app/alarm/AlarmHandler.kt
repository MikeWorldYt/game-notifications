// Decides what happens when an alarm fires or when all alarms must be rebuilt.
package com.gamenotif.app.alarm

import android.util.Log
import com.gamenotif.app.data.QuietHours
import com.gamenotif.app.data.TaskRepository
import com.gamenotif.core.Task
import com.gamenotif.core.TaskState
import java.time.Duration
import java.time.Instant

class AlarmHandler(
    private val repository: TaskRepository,
    private val notifier: Notifier,
    private val quietHours: QuietHours,
) {
    suspend fun onAlarm(taskId: String, now: Instant) {
        val task = activeTask(taskId) ?: return
        fire(task, now)
    }

    suspend fun onPreAlert(taskId: String, due: Instant, now: Instant) {
        val task = activeTask(taskId) ?: return
        val fireAt = task.nextFireAt
        if (fireAt == null || !fireAt.isAfter(now)) return
        // Only one pre-alert is armed at a time; skipping past `due` keeps an early wake-up from repeating it.
        repository.rearm(task, maxOf(now, due))
        // Quiet hours set after scheduling drop this pre-alert.
        if (quietHours.window.contains(now)) return
        notifier.showPreAlert(task, roundUpToMinute(Duration.between(now, fireAt)))
    }

    // Alarms are lost on reboot, clock change or update; ones that came due meanwhile fire late.
    suspend fun rescheduleAll(now: Instant) {
        repository.activeTasks().forEach { task ->
            try {
                if (task.nextFireAt?.isAfter(now) == false) fire(task, now) else repository.reschedule(task, now)
            } catch (e: IllegalArgumentException) {
                Log.e(TAG, "Could not reschedule task ${task.id}", e)
            }
        }
    }

    private suspend fun activeTask(taskId: String): Task? {
        val task = repository.get(taskId)
        if (task == null) {
            Log.w(TAG, "Alarm fired for unknown task $taskId")
            return null
        }
        return task.takeIf { !it.deleted && it.state == TaskState.ACTIVE }
    }

    // Computing from the scheduled instant keeps an early wake-up from re-firing the same alert.
    // Inside quiet hours the row is kept as is and only its alarm moves to the window end, so the alert is not lost.
    private suspend fun fire(task: Task, now: Instant) {
        if (quietHours.window.contains(now)) {
            repository.rearm(task)
            return
        }
        notifier.show(task)
        val scheduled = task.nextFireAt ?: now
        repository.reschedule(task, maxOf(now, scheduled))
    }

    private fun roundUpToMinute(d: Duration): Duration = Duration.ofMinutes((d.seconds + 59) / 60)

    private companion object {
        const val TAG = "AlarmHandler"
    }
}
