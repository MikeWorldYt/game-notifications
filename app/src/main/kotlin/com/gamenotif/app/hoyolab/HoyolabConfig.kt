// On-device HoYoLAB settings; the cookies stay in encrypted prefs only, never in Room, sync, logs or notifications.
package com.gamenotif.app.hoyolab

import android.content.Context
import android.content.SharedPreferences
import com.gamenotif.app.data.SecurePrefs

class HoyolabConfig(private val context: Context) {
    private val prefs = context.getSharedPreferences("hoyolab", Context.MODE_PRIVATE)
    private val securePrefs: SharedPreferences by lazy { SecurePrefs.open(context, SECURE_FILE) }

    var enabled: Boolean
        get() = prefs.getBoolean(KEY_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ENABLED, value).apply()

    var cookies: String
        get() = securePrefs.getString(KEY_COOKIES, "").orEmpty()
        set(value) = securePrefs.edit().putString(KEY_COOKIES, value).apply()

    // UTC epoch millis of the last successful HoYoLAB read; 0 means never.
    var lastSyncAt: Long
        get() = prefs.getLong(KEY_LAST_SYNC_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC_AT, value).apply()

    var lastStatus: String
        get() = prefs.getString(KEY_LAST_STATUS, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_LAST_STATUS, value).apply()

    val hasCookies: Boolean get() = cookies.isNotEmpty()

    val isReady: Boolean get() = enabled && hasCookies

    fun removeCookies() {
        securePrefs.edit().remove(KEY_COOKIES).apply()
        prefs.edit().remove(KEY_LAST_SYNC_AT).remove(KEY_LAST_STATUS).apply()
    }

    private companion object {
        const val SECURE_FILE = "hoyolab_secure"
        const val KEY_ENABLED = "enabled"
        const val KEY_COOKIES = "cookies"
        const val KEY_LAST_SYNC_AT = "last_sync_at"
        const val KEY_LAST_STATUS = "last_status"
    }
}
