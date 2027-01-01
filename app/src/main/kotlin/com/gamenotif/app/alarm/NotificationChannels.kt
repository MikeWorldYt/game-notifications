// Channel sound is fixed once created, so each distinct reminder sound gets its own channel, keyed by a hash of its URI.
package com.gamenotif.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import com.gamenotif.app.R
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.app.data.ReminderSoundStore
import com.gamenotif.app.data.importedSoundTitle
import com.gamenotif.app.l10n.localized
import java.io.IOException
import java.security.MessageDigest

class NotificationChannels(private val context: Context, private val sounds: ReminderSoundStore) {
    private val manager = context.getSystemService(NotificationManager::class.java)

    fun ensureDefault() {
        val name = context.localized().getString(R.string.channel_reminders)
        manager.createNotificationChannel(NotificationChannel(DEFAULT_ID, name, NotificationManager.IMPORTANCE_HIGH))
    }

    // Recreating an existing channel only renames it, so its sound and the user's importance stay in force.
    fun refreshNames() {
        ensureDefault()
        manager.notificationChannels.filter { it.id.startsWith(PREFIX) }.forEach {
            manager.createNotificationChannel(NotificationChannel(it.id, soundChannelName(it.sound), it.importance))
        }
    }

    // An existing channel is reused as is, so importance or mute changes the user made in settings stay in force.
    fun channelFor(prefs: NotificationPrefs): String {
        val id = idFor(prefs)
        if (id == DEFAULT_ID) return DEFAULT_ID
        val uri = prefs.soundUri?.let(Uri::parse)
        if (uri != null && !(readable(uri) && sounds.grantToSystem(uri))) return DEFAULT_ID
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
        return NotificationChannel(id, soundChannelName(uri), NotificationManager.IMPORTANCE_HIGH).apply {
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            setSound(uri, if (uri == null) null else attributes)
        }
    }

    private fun soundChannelName(uri: Uri?): String {
        val text = context.localized()
        val title = uri?.let { soundTitle(context, it) } ?: text.getString(R.string.sound_silent)
        return text.getString(R.string.channel_reminders_sound, title)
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
    importedSoundTitle(context, uri) ?: RingtoneManager.getRingtone(context, uri)?.getTitle(context)
} catch (e: SecurityException) {
    Log.w("SoundTitle", "Could not read the title of $uri", e)
    null
} catch (e: IllegalArgumentException) {
    Log.w("SoundTitle", "Could not read the title of $uri", e)
    null
}
