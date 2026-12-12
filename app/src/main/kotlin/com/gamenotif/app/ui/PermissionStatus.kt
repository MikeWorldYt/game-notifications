// Snapshot of the system settings that decide whether alarms ring on time.
package com.gamenotif.app.ui

import android.app.AlarmManager
import android.content.Context
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import com.gamenotif.app.alarm.canScheduleExact

data class PermissionStatus(
    val notifications: Boolean,
    val exactAlarms: Boolean,
    val batteryUnrestricted: Boolean,
) {
    companion object {
        fun read(context: Context): PermissionStatus = PermissionStatus(
            notifications = NotificationManagerCompat.from(context).areNotificationsEnabled(),
            exactAlarms = context.getSystemService(AlarmManager::class.java).canScheduleExact(),
            batteryUnrestricted = context.getSystemService(PowerManager::class.java)
                .isIgnoringBatteryOptimizations(context.packageName),
        )
    }
}
