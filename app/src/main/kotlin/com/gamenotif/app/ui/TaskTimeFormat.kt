// Turns next-fire instants into the relative and absolute strings shown in the task list.
package com.gamenotif.app.ui

import android.content.Context
import com.gamenotif.app.R
import com.gamenotif.app.l10n.appLocale
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun absoluteText(context: Context, at: Instant): String =
    DateTimeFormatter.ofPattern("d MMM, HH:mm", context.appLocale).format(at.atZone(ZoneId.systemDefault()))

fun relativeText(context: Context, at: Instant, now: Instant): String {
    val remaining = Duration.between(now, at)
    return if (remaining.isNegative || remaining.isZero) {
        context.getString(R.string.time_now)
    } else {
        context.getString(R.string.time_in, durationText(context, remaining))
    }
}

fun durationText(context: Context, d: Duration): String {
    val days = d.toDays().toInt()
    val hours = (d.toHours() % 24).toInt()
    val minutes = (d.toMinutes() % 60).toInt()
    return when {
        days >= 2 || (days == 1 && hours == 0) -> context.resources.getQuantityString(R.plurals.days, days, days)
        days == 1 -> context.getString(R.string.time_day_hours, hours)
        hours > 0 && minutes == 0 -> context.getString(R.string.time_hours, hours)
        hours > 0 -> context.getString(R.string.time_hours_minutes, hours, minutes)
        minutes > 0 -> context.getString(R.string.time_minutes, minutes)
        else -> context.getString(R.string.time_under_minute)
    }
}
