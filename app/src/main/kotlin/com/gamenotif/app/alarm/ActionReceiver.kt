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
        val actions = (context.applicationContext as GameNotifApp).container.notificationActions
        val snooze = SNOOZE_PRESETS[intent.action]
        when {
            intent.action == ACTION_CLAIMED -> runAsync(TAG) { actions.onClaimed(taskId, Instant.now()) }
            snooze != null -> actions.onSnooze(taskId, Instant.now(), snooze)
            else -> Log.w(TAG, "Ignoring unexpected action ${intent.action}")
        }
    }

    companion object {
        private const val TAG = "ActionReceiver"
        const val ACTION_CLAIMED = "com.gamenotif.app.action.CLAIMED"

        // The short preset keeps the original action so buttons posted before an update still work.
        val SNOOZE_PRESETS: Map<String, Duration> = linkedMapOf(
            "com.gamenotif.app.action.SNOOZE" to Duration.ofMinutes(10),
            "com.gamenotif.app.action.SNOOZE_LONG" to Duration.ofHours(1),
        )
    }
}
