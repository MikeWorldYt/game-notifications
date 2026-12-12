// Per-reminder notification look and sound; local only, never synced, so it lives outside the tasks table.
package com.gamenotif.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_prefs")
data class NotificationPrefsEntity(
    @PrimaryKey @ColumnInfo(name = "task_id") val taskId: String,
    @ColumnInfo(name = "sound_uri") val soundUri: String?,
    val silent: Boolean,
    @ColumnInfo(name = "title_template") val titleTemplate: String?,
    @ColumnInfo(name = "body_template") val bodyTemplate: String?,
    @ColumnInfo(name = "use_banner_image") val useBannerImage: Boolean,
)

// A null sound with silent off means the default reminders channel.
data class NotificationPrefs(
    val soundUri: String? = null,
    val silent: Boolean = false,
    val titleTemplate: String = "",
    val bodyTemplate: String = "",
    val useBannerImage: Boolean = false,
) {
    val isDefault: Boolean get() = this == NotificationPrefs()
}

fun NotificationPrefsEntity.toPrefs(): NotificationPrefs = NotificationPrefs(
    soundUri = soundUri,
    silent = silent,
    titleTemplate = titleTemplate.orEmpty(),
    bodyTemplate = bodyTemplate.orEmpty(),
    useBannerImage = useBannerImage,
)

fun NotificationPrefs.toEntity(taskId: String): NotificationPrefsEntity = NotificationPrefsEntity(
    taskId = taskId,
    soundUri = soundUri,
    silent = silent,
    titleTemplate = titleTemplate.ifBlank { null },
    bodyTemplate = bodyTemplate.ifBlank { null },
    useBannerImage = useBannerImage,
)
