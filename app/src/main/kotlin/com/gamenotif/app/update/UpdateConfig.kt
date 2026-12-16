// On-device updater settings: opt-out toggle, check throttle and the version the user postponed.
package com.gamenotif.app.update

import android.content.Context

class UpdateConfig(context: Context) {
    private val prefs = context.getSharedPreferences("update", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    // UTC epoch millis of the last attempt; 0 means never.
    var lastCheckAt: Long
        get() = prefs.getLong(KEY_LAST_CHECK_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK_AT, value).apply()

    var dismissedVersion: String
        get() = prefs.getString(KEY_DISMISSED, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_DISMISSED, value).apply()

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_LAST_CHECK_AT = "last_check_at"
        const val KEY_DISMISSED = "dismissed_version"
    }
}
