// Queries over the local notification_prefs table.
package com.gamenotif.app.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface NotificationPrefsDao {
    @Query("SELECT * FROM notification_prefs WHERE task_id = :taskId")
    suspend fun get(taskId: String): NotificationPrefsEntity?

    @Query("SELECT * FROM notification_prefs")
    suspend fun all(): List<NotificationPrefsEntity>

    @Upsert
    suspend fun upsert(prefs: NotificationPrefsEntity)

    @Query("DELETE FROM notification_prefs WHERE task_id = :taskId")
    suspend fun delete(taskId: String)
}
