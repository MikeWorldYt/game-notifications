// Rebuilds alarms after events that clear them or shift wall-clock time.
package com.gamenotif.app.alarm

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.gamenotif.app.GameNotifApp
import java.time.Instant

class SystemEventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED_ACTIONS) {
            Log.w(TAG, "Ignoring unexpected action ${intent.action}")
            return
        }
        val app = (context.applicationContext as GameNotifApp).container
        runAsync(TAG) {
            val now = Instant.now()
            app.alarmHandler.rescheduleAll(now)
            app.notificationActions.restoreSnoozes(now)
        }
    }

    private companion object {
        const val TAG = "SystemEventReceiver"
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED,
        )
    }
}
