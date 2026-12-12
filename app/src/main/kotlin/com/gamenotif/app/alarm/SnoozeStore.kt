// Persists pending snoozes so they can be rearmed after a reboot without touching the task row.
package com.gamenotif.app.alarm

import android.content.Context
import java.time.Instant

class SnoozeStore(context: Context) {
    private val prefs = context.getSharedPreferences("snoozes", Context.MODE_PRIVATE)

    fun put(taskId: String, at: Instant) {
        prefs.edit().putLong(taskId, at.toEpochMilli()).apply()
    }

    fun remove(taskId: String) {
        prefs.edit().remove(taskId).apply()
    }

    fun all(): Map<String, Instant> =
        prefs.all.mapNotNull { (id, value) -> (value as? Long)?.let { id to Instant.ofEpochMilli(it) } }.toMap()
}
