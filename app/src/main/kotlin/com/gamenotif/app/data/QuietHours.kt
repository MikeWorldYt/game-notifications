// Global do-not-disturb window: alerts due inside it are deferred to its end instead of being dropped.
package com.gamenotif.app.data

import android.content.Context
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

data class QuietWindow(
    val enabled: Boolean = false,
    val start: LocalTime = LocalTime.of(23, 0),
    val end: LocalTime = LocalTime.of(8, 0),
) {
    fun contains(at: Instant, zone: ZoneId = ZoneId.systemDefault()): Boolean = endOf(at, zone) != null

    fun defer(at: Instant, zone: ZoneId = ZoneId.systemDefault()): Instant = endOf(at, zone) ?: at

    // Wall-clock window in the phone's zone; start after end means it crosses midnight.
    private fun endOf(at: Instant, zone: ZoneId): Instant? {
        if (!enabled || start == end) return null
        val local = at.atZone(zone)
        val time = local.toLocalTime()
        val date = local.toLocalDate()
        val endDate = when {
            start < end -> if (time >= start && time < end) date else return null
            time >= start -> date.plusDays(1)
            time < end -> date
            else -> return null
        }
        // atZone moves a DST-gap end forward, which can never land before `at`.
        return maxOf(at, endDate.atTime(end).atZone(zone).toInstant())
    }
}

class QuietHours(context: Context) {
    private val prefs = context.getSharedPreferences("quiet_hours", Context.MODE_PRIVATE)

    var window: QuietWindow
        get() {
            val defaults = QuietWindow()
            return QuietWindow(
                enabled = prefs.getBoolean(KEY_ENABLED, defaults.enabled),
                start = LocalTime.ofSecondOfDay(prefs.getInt(KEY_START, defaults.start.toSecondOfDay()).toLong()),
                end = LocalTime.ofSecondOfDay(prefs.getInt(KEY_END, defaults.end.toSecondOfDay()).toLong()),
            )
        }
        // Committed synchronously so a reschedule right after the save reads the new window.
        set(value) {
            val saved = prefs.edit()
                .putBoolean(KEY_ENABLED, value.enabled)
                .putInt(KEY_START, value.start.toSecondOfDay())
                .putInt(KEY_END, value.end.toSecondOfDay())
                .commit()
            check(saved) { "Could not save quiet hours" }
        }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_START = "start_second"
        const val KEY_END = "end_second"
    }
}
