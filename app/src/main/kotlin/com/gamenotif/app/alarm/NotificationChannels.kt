// Channel sound is fixed once created, so each distinct reminder sound gets its own channel, keyed by a hash of its URI.
package com.gamenotif.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import com.gamenotif.app.data.NotificationPrefs
import java.io.IOException
import java.security.MessageDigest

class NotificationChannels(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    fun ensureDefault() {
        manager.createNotificationChannel(NotificationChannel(DEFAULT_ID, "Reminders", NotificationManager.IMPORTANCE_HIGH))
    }

    // An existing channel is reused as is, so importance or mute changes the user made in settings stay in force.
    fun channelFor(prefs: NotificationPrefs): String {
        val id = idFor(prefs)
        if (id == DEFAULT_ID) return DEFAULT_ID
        val uri = prefs.soundUri?.let(Uri::parse)
        if (uri != null && !readable(uri)) return DEFAULT_ID
        if (manager.getNotificationChannel(id) == null) manager.createNotificationChannel(newChannel(id, uri))
        return id
    }

    fun prune(inUse: List<NotificationPrefs>) {
        val keep = inUse.map(::idFor).toSet()
        manager.notificationChannels.filter { it.id.startsWith(PREFIX) && it.id !in keep }.forEach {
            try {
                manager.deleteNotificationChannel(it.id)
            } catch (e: SecurityException) {
                Log.w(TAG, "Could not delete channel ${it.id}", e)
            }
        }
    }

    private fun newChannel(id: String, uri: Uri?): NotificationChannel {
        val title = uri?.let { soundTitle(context, it) } ?: "Silent"
        return NotificationChannel(id, "Reminders – $title", NotificationManager.IMPORTANCE_HIGH).apply {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            setSound(uri, if (uri == null) null else attributes)
        }
    }

    private fun readable(uri: Uri): Boolean = try {
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { true } ?: false
    } catch (e: IOException) {
        unreadable(uri, e)
    } catch (e: SecurityException) {
        unreadable(uri, e)
    } catch (e: IllegalArgumentException) {
        unreadable(uri, e)
    }

    private fun unreadable(uri: Uri, e: Exception): Boolean {
        Log.w(TAG, "Sound $uri is not readable, using the default channel", e)
        return false
    }

    companion object {
        private const val TAG = "NotificationChannels"
        const val DEFAULT_ID = "reminders"
        private const val PREFIX = "gn_reminders_"

        fun idFor(prefs: NotificationPrefs): String = when {
            prefs.silent -> "${PREFIX}silent"
            prefs.soundUri == null -> DEFAULT_ID
            else -> PREFIX + sha256(prefs.soundUri).take(16)
        }

        private fun sha256(text: String): String =
            MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}

fun soundTitle(context: Context, uri: Uri): String? = try {
    RingtoneManager.getRingtone(context, uri)?.getTitle(context)
} catch (e: SecurityException) {
    Log.w("SoundTitle", "Could not read the title of $uri", e)
    null
} catch (e: IllegalArgumentException) {
    Log.w("SoundTitle", "Could not read the title of $uri", e)
    null
}
