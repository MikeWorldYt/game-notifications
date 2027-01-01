// On-device settings of one account link; its secret stays in its own encrypted prefs file, never in Room, sync, logs or notifications.
package com.gamenotif.app.link

import android.content.Context
import android.content.SharedPreferences
import com.gamenotif.app.data.SecurePrefs

class LinkConfig(
    private val context: Context,
    prefsName: String,
    private val secureFile: String,
    private val secretKey: String,
) {
    private val prefs = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    private val securePrefs: SharedPreferences by lazy { SecurePrefs.open(context, secureFile) }

    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    var secret: String
        get() = securePrefs.getString(secretKey, "").orEmpty()
        set(value) = securePrefs.edit().putString(secretKey, value).apply()

    // UTC epoch millis of the last successful read; 0 means never.
    var lastSyncAt: Long
        get() = prefs.getLong(KEY_LAST_SYNC_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC_AT, value).apply()

    var lastStatus: LinkStatus?
        get() = LinkStatus.decode(prefs.getString(KEY_LAST_STATUS, "").orEmpty())
        set(value) = prefs.edit().putString(KEY_LAST_STATUS, value?.encode()).apply()

    val hasSecret: Boolean get() = secret.isNotEmpty()

    val isReady: Boolean get() = enabled && hasSecret

    fun removeSecret() {
        securePrefs.edit().remove(secretKey).apply()
        prefs.edit().remove(KEY_LAST_SYNC_AT).remove(KEY_LAST_STATUS).apply()
    }

    private companion object {
        const val KEY_ENABLED = "enabled"
        const val KEY_LAST_SYNC_AT = "last_sync_at"
        const val KEY_LAST_STATUS = "last_status"
    }
}
