// Entry point for a fired task alarm, even when the app process was killed.
package com.gamenotif.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.gamenotif.app.GameNotifApp
import java.time.Instant

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.data?.lastPathSegment
        if (taskId == null) {
            Log.e(TAG, "Alarm received without a task id")
            return
        }
        val app = (context.applicationContext as GameNotifApp).container
        val due = Instant.ofEpochMilli(intent.getLongExtra(AlarmScheduler.EXTRA_DUE, 0))
        when (intent.data?.host) {
            AlarmScheduler.SNOOZE_HOST -> runAsync(TAG) { app.notificationActions.onSnoozeDue(taskId, Instant.now()) }
            AlarmScheduler.PRE_ALERT_HOST -> runAsync(TAG) { app.alarmHandler.onPreAlert(taskId, due, Instant.now()) }
            else -> runAsync(TAG) { app.alarmHandler.onAlarm(taskId, Instant.now()) }
        }
    }

    private companion object {
        const val TAG = "AlarmReceiver"
    }
}
