// Lets the in-progress notification settings survive rotation and process death with the create form.
package com.gamenotif.app.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.gamenotif.app.data.NotificationPrefs

val NotificationPrefsSaver: Saver<NotificationPrefs, Any> = listSaver(
    save = { listOf(it.soundUri, it.silent, it.titleTemplate, it.bodyTemplate, it.useBannerImage) },
    restore = {
        NotificationPrefs(
            soundUri = it[0] as String?,
            silent = it[1] as Boolean,
            titleTemplate = it[2] as String,
            bodyTemplate = it[3] as String,
            useBannerImage = it[4] as Boolean,
        )
    },
)
