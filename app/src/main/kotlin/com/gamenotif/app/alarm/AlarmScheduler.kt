// System alarms survive app kills, so every task fire goes through AlarmManager.
package com.gamenotif.app.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import com.gamenotif.app.data.QuietHours
import java.time.Instant

fun AlarmManager.canScheduleExact(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S || canScheduleExactAlarms()

class AlarmScheduler(private val context: Context, private val quietHours: QuietHours) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    // A pre-alert that quiet hours would push to or past the real fire adds nothing, so it is dropped.
    fun schedule(taskId: String, at: Instant, preAlertAt: Instant?) {
        val now = Instant.now()
        val fireAt = effective(at, now)
        set(taskId, fireAt, pendingIntent(taskId, TASK_HOST))
        val preAt = preAlertAt?.takeIf { it.isAfter(now) }?.let { effective(it, now) }?.takeIf { it.isBefore(fireAt) }
        if (preAt != null) set(taskId, preAt, pendingIntent(taskId, PRE_ALERT_HOST, preAt)) else cancelPreAlert(taskId)
    }

    fun scheduleSnooze(taskId: String, at: Instant) =
        set(taskId, effective(at, Instant.now()), pendingIntent(taskId, SNOOZE_HOST))

    fun cancelSnooze(taskId: String) {
        alarmManager.cancel(pendingIntent(taskId, SNOOZE_HOST))
    }

    fun cancel(taskId: String) {
        alarmManager.cancel(pendingIntent(taskId, TASK_HOST))
        cancelPreAlert(taskId)
    }

    private fun cancelPreAlert(taskId: String) {
        alarmManager.cancel(pendingIntent(taskId, PRE_ALERT_HOST))
    }

    // The stored fire instant stays untouched; only the system alarm moves out of quiet hours.
    private fun effective(at: Instant, now: Instant): Instant = quietHours.window.defer(maxOf(at, now))

    private fun set(taskId: String, at: Instant, intent: PendingIntent) {
        if (alarmManager.canScheduleExact()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), intent)
        } else {
            Log.w(TAG, "Exact alarm permission missing, scheduling inexact alarm for $taskId")
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toEpochMilli(), intent)
        }
    }

    // Host and task id live in the data URI so task, pre-alert and snooze alarms never replace each other.
    private fun pendingIntent(taskId: String, host: String, due: Instant? = null): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).setData(Uri.parse("gamenotif://$host/$taskId"))
        if (due != null) intent.putExtra(EXTRA_DUE, due.toEpochMilli())
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        private const val TAG = "AlarmScheduler"
        private const val TASK_HOST = "task"
        const val SNOOZE_HOST = "snooze"
        const val PRE_ALERT_HOST = "prealert"
        const val EXTRA_DUE = "due"
    }
}
