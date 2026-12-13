// Holds the app-wide singletons so receivers, workers and view models share one wiring point.
package com.gamenotif.app

import android.content.Context
import com.gamenotif.app.alarm.AlarmHandler
import com.gamenotif.app.alarm.AlarmScheduler
import com.gamenotif.app.alarm.NotificationActions
import com.gamenotif.app.alarm.NotificationChannels
import com.gamenotif.app.alarm.Notifier
import com.gamenotif.app.alarm.SnoozeStore
import com.gamenotif.app.data.AppDatabase
import com.gamenotif.app.data.NotificationPrefsRepository
import com.gamenotif.app.data.QuietHours
import com.gamenotif.app.data.QuietWindow
import com.gamenotif.app.data.ReminderImageStore
import com.gamenotif.app.data.TaskRepository
import com.gamenotif.app.hoyolab.HoyolabApi
import com.gamenotif.app.hoyolab.HoyolabAutoRefresh
import com.gamenotif.app.hoyolab.HoyolabConfig
import com.gamenotif.app.hoyolab.HoyolabSync
import com.gamenotif.app.sync.SyncApi
import com.gamenotif.app.sync.SyncConfig
import com.gamenotif.app.sync.SyncEngine
import com.gamenotif.app.sync.SyncScheduler
import java.time.Instant

class AppContainer(private val context: Context) {
    val quietHours = QuietHours(context)
    private val scheduler = AlarmScheduler(context, quietHours)
    private val database = AppDatabase.build(context)
    private val channels = NotificationChannels(context).also { it.ensureDefault() }

    val notificationPrefs = NotificationPrefsRepository(database.notificationPrefsDao(), channels)
    val notifier = Notifier(context, channels, notificationPrefs)
    val repository = TaskRepository(database.taskDao(), scheduler, notificationPrefs)
    val images = ReminderImageStore(context)
    val syncConfig = SyncConfig(context)
    val syncEngine = SyncEngine(repository, syncConfig, SyncApi(syncConfig))
    val hoyolabConfig = HoyolabConfig(context)
    val hoyolabSync = HoyolabSync(repository, hoyolabConfig, HoyolabApi(), onTasksChanged = { requestSync() })
    val hoyolabAutoRefresh = HoyolabAutoRefresh(context, hoyolabConfig, hoyolabSync)
    val alarmHandler = AlarmHandler(repository, notifier, quietHours)
    val notificationActions = NotificationActions(repository, scheduler, notifier, SnoozeStore(context), quietHours)

    // Every armed alarm was placed with the old window, so all of them are rebuilt.
    suspend fun saveQuietHours(window: QuietWindow, now: Instant) {
        quietHours.window = window
        alarmHandler.rescheduleAll(now)
        notificationActions.restoreSnoozes(now)
    }

    fun startSyncIfConfigured() = SyncScheduler.startIfConfigured(context, syncConfig)

    fun requestSync() = SyncScheduler.syncNow(context)
}
