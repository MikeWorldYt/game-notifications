// Remembers that the user dismissed the home connect-accounts banner; app-local, not synced.
package com.gamenotif.app.data

import android.content.Context

class AccountsBannerPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("home_banners", Context.MODE_PRIVATE)

    var dismissed: Boolean
        get() = prefs.getBoolean(KEY_ACCOUNTS_DISMISSED, false)
        set(value) = prefs.edit().putBoolean(KEY_ACCOUNTS_DISMISSED, value).apply()

    private companion object {
        const val KEY_ACCOUNTS_DISMISSED = "accounts_dismissed"
    }
}
