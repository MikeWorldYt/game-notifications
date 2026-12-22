// App-local zone for the reset time of custom reminders; each reminder stores its own copy, so changing it rewrites nothing.
package com.gamenotif.app.data

import android.content.Context
import java.time.DateTimeException
import java.time.ZoneId

class ZoneSettings(context: Context) {
    private val prefs = context.getSharedPreferences("zone_settings", Context.MODE_PRIVATE)

    // Null follows the device zone, even after the phone moves to another zone.
    var zoneId: String?
        get() = prefs.getString(KEY_ZONE, null)
        set(value) = prefs.edit().putString(KEY_ZONE, value).apply()

    val zone: ZoneId get() = zoneId?.let(::parseOrNull) ?: ZoneId.systemDefault()

    private fun parseOrNull(id: String): ZoneId? = try {
        ZoneId.of(id)
    } catch (e: DateTimeException) {
        null
    }

    companion object {
        private const val KEY_ZONE = "zone_id"
    }
}
