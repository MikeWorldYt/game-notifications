// Turns next-fire instants into the relative and absolute strings shown in the task list.
package com.gamenotif.app.ui

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val ABSOLUTE_FORMAT = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm")

fun absoluteText(at: Instant): String = ABSOLUTE_FORMAT.format(at.atZone(ZoneId.systemDefault()))

fun relativeText(at: Instant, now: Instant): String {
    val remaining = Duration.between(now, at)
    return if (remaining.isNegative || remaining.isZero) "now" else "in ${durationText(remaining)}"
}

fun durationText(d: Duration): String {
    val days = d.toDays()
    val hours = d.toHours() % 24
    val minutes = d.toMinutes() % 60
    return when {
        days >= 2 -> "$days days"
        days == 1L -> if (hours == 0L) "1 day" else "1 day $hours h"
        hours > 0 -> if (minutes == 0L) "$hours h" else "$hours h $minutes min"
        minutes > 0 -> "$minutes min"
        else -> "<1 min"
    }
}
