// Entry point for the notification buttons, even when the app process was killed.
package com.gamenotif.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.gamenotif.app.GameNotifApp
import java.time.Duration
import java.time.Instant

class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.data?.lastPathSegment
        if (taskId == null) {
            Log.e(TAG, "Action received without a task id")
            return
        }
        val container = (context.applicationContext as GameNotifApp).container
        val actions = container.notificationActions
        when {
            intent.action == ACTION_CLAIMED -> runAsync(TAG) { actions.onClaimed(taskId, Instant.now()) }
            intent.action == ACTION_SNOOZE -> actions.onSnooze(taskId, Instant.now(), container.snoozeSettings.duration)
            intent.action == ACTION_SNOOZE_LONG -> actions.onSnooze(taskId, Instant.now(), Duration.ofHours(1))
            else -> Log.w(TAG, "Ignoring unexpected action ${intent.action}")
        }
    }

    companion object {
        private const val TAG = "ActionReceiver"
        const val ACTION_CLAIMED = "com.gamenotif.app.action.CLAIMED"

        const val ACTION_SNOOZE = "com.gamenotif.app.action.SNOOZE"

        // Kept so buttons posted by an older version still work.
        private const val ACTION_SNOOZE_LONG = "com.gamenotif.app.action.SNOOZE_LONG"
    }
}
