// App-private sync settings: where the server is, how to authenticate, and the last full sync.
package com.gamenotif.app.sync

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.IOException
import java.security.GeneralSecurityException

class SyncConfig(private val context: Context) {
    private val prefs = context.getSharedPreferences("sync", Context.MODE_PRIVATE)
    private val securePrefs: SharedPreferences by lazy { openSecurePrefs().also(::migratePlainToken) }

    var baseUrl: String
        get() = prefs.getString(KEY_BASE_URL, "").orEmpty()
        set(value) = prefs.edit().putString(KEY_BASE_URL, value.trim().trimEnd('/')).apply()

    var token: String
        get() = securePrefs.getString(KEY_TOKEN, "").orEmpty()
        set(value) = securePrefs.edit().putString(KEY_TOKEN, value.trim()).apply()

    // UTC epoch millis of the last fully successful sync; 0 means never.
    var lastSyncAt: Long
        get() = prefs.getLong(KEY_LAST_SYNC_AT, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SYNC_AT, value).apply()

    val isConfigured: Boolean get() = baseUrl.isNotEmpty() && token.isNotEmpty()

    private fun migratePlainToken(secure: SharedPreferences) {
        val plain = prefs.getString(KEY_TOKEN, null) ?: return
        if (plain.isNotEmpty() && secure.getString(KEY_TOKEN, null).isNullOrEmpty()) {
            secure.edit().putString(KEY_TOKEN, plain).apply()
        }
        prefs.edit().remove(KEY_TOKEN).apply()
    }

    // A keystore key lost to a restore or reset makes the old file unreadable: drop it, so the user re-enters the token.
    private fun openSecurePrefs(): SharedPreferences {
        try {
            return createSecurePrefs()
        } catch (first: GeneralSecurityException) {
            context.deleteSharedPreferences(SECURE_FILE)
            return retryCreate(first)
        } catch (first: IOException) {
            context.deleteSharedPreferences(SECURE_FILE)
            return retryCreate(first)
        }
    }

    private fun retryCreate(first: Exception): SharedPreferences = try {
        createSecurePrefs()
    } catch (e: GeneralSecurityException) {
        throw IllegalStateException("Secure token storage unavailable: ${first.message}", e)
    } catch (e: IOException) {
        throw IllegalStateException("Secure token storage unavailable: ${first.message}", e)
    }

    private fun createSecurePrefs(): SharedPreferences {
        val key = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        return EncryptedSharedPreferences.create(
            context,
            SECURE_FILE,
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    private companion object {
        const val SECURE_FILE = "sync_secure"
        const val KEY_BASE_URL = "base_url"
        const val KEY_TOKEN = "token"
        const val KEY_LAST_SYNC_AT = "last_sync_at"
    }
}
