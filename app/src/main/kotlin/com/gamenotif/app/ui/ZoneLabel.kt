// Display-only zone names; stored ids stay untouched.
package com.gamenotif.app.ui

private val ETC_GMT = Regex("^Etc/GMT([+-])(\\d{1,2})$")

const val DEVICE_ZONE_LABEL = "Device time zone"

fun zoneLabel(id: String): String {
    val match = ETC_GMT.matchEntire(id.trim()) ?: return id
    val hours = match.groupValues[2].toInt()
    if (hours == 0) return "UTC"
    // POSIX-style ids invert the sign: Etc/GMT+5 is UTC-5.
    val sign = if (match.groupValues[1] == "+") "-" else "+"
    return "UTC$sign$hours"
}
