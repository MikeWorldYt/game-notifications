// App-local global snooze length used by the reminder's snooze button; not synced.
package com.gamenotif.app.data

import android.content.Context
import java.time.Duration

class SnoozeSettings(context: Context) {
    private val prefs = context.getSharedPreferences("snooze_settings", Context.MODE_PRIVATE)

    var minutes: Long
        get() = prefs.getLong(KEY_MINUTES, DEFAULT_MINUTES).coerceIn(MIN_MINUTES, MAX_MINUTES)
        set(value) = prefs.edit().putLong(KEY_MINUTES, value.coerceIn(MIN_MINUTES, MAX_MINUTES)).apply()

    val duration: Duration get() = Duration.ofMinutes(minutes)

    companion object {
        const val DEFAULT_MINUTES = 5L
        const val MIN_MINUTES = 1L
        const val MAX_MINUTES = 720L
        private const val KEY_MINUTES = "minutes"
    }
}
