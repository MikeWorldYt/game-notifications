// Encrypted app-private prefs for secrets (sync token, HoYoLAB cookies, SKPORT token) that must never sit in plain files.
package com.gamenotif.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.io.IOException
import java.security.GeneralSecurityException

object SecurePrefs {
    // A keystore key lost to a restore or reset makes the old file unreadable: drop it, so the user re-enters the secret.
    fun open(context: Context, file: String): SharedPreferences {
        try {
            return create(context, file)
        } catch (first: GeneralSecurityException) {
            context.deleteSharedPreferences(file)
            return retryCreate(context, file, first)
        } catch (first: IOException) {
            context.deleteSharedPreferences(file)
            return retryCreate(context, file, first)
        }
    }

    private fun retryCreate(context: Context, file: String, first: Exception): SharedPreferences = try {
        create(context, file)
    } catch (e: GeneralSecurityException) {
        throw IllegalStateException("Secure storage unavailable: ${first.message}", e)
    } catch (e: IOException) {
        throw IllegalStateException("Secure storage unavailable: ${first.message}", e)
    }

    private fun create(context: Context, file: String): SharedPreferences {
        val key = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
        return EncryptedSharedPreferences.create(
            context,
            file,
            key,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }
}
