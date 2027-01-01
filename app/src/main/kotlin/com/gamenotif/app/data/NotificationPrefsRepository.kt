// Stores per-reminder notification prefs and drops sound channels no reminder uses anymore.
package com.gamenotif.app.data

import com.gamenotif.app.alarm.NotificationChannels

class NotificationPrefsRepository(
    private val dao: NotificationPrefsDao,
    private val channels: NotificationChannels,
    private val sounds: ReminderSoundStore,
) {
    suspend fun get(taskId: String): NotificationPrefs = dao.get(taskId)?.toPrefs() ?: NotificationPrefs()

    // Untouched settings keep no row, so a reminder without one behaves exactly as before.
    suspend fun save(taskId: String, prefs: NotificationPrefs) {
        sounds.touch(dao.get(taskId)?.soundUri)
        if (prefs.isDefault) dao.delete(taskId) else dao.upsert(prefs.toEntity(taskId))
        pruneChannels()
    }

    suspend fun delete(taskId: String) {
        val stored = dao.get(taskId) ?: return
        sounds.touch(stored.soundUri)
        dao.delete(taskId)
        pruneChannels()
    }

    suspend fun pruneSounds() = sounds.prune(dao.all().mapNotNull { it.soundUri }.toSet())

    private suspend fun pruneChannels() = channels.prune(dao.all().map { it.toPrefs() })
}
