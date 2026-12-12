// Stores per-reminder notification prefs and drops sound channels no reminder uses anymore.
package com.gamenotif.app.data

import com.gamenotif.app.alarm.NotificationChannels

class NotificationPrefsRepository(
    private val dao: NotificationPrefsDao,
    private val channels: NotificationChannels,
) {
    suspend fun get(taskId: String): NotificationPrefs = dao.get(taskId)?.toPrefs() ?: NotificationPrefs()

    // Untouched settings keep no row, so a reminder without one behaves exactly as before.
    suspend fun save(taskId: String, prefs: NotificationPrefs) {
        if (prefs.isDefault) dao.delete(taskId) else dao.upsert(prefs.toEntity(taskId))
        pruneChannels()
    }

    suspend fun delete(taskId: String) {
        if (dao.get(taskId) == null) return
        dao.delete(taskId)
        pruneChannels()
    }

    private suspend fun pruneChannels() = channels.prune(dao.all().map { it.toPrefs() })
}
