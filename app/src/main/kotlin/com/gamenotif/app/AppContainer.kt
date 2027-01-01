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
import com.gamenotif.app.data.AppLanguage
import com.gamenotif.app.data.LanguageSettings
import com.gamenotif.app.data.NotificationPrefsRepository
import com.gamenotif.app.data.QuietHours
import com.gamenotif.app.data.SnoozeSettings
import com.gamenotif.app.data.ZoneSettings
import com.gamenotif.app.data.QuietWindow
import com.gamenotif.app.data.ReminderImageStore
import com.gamenotif.app.data.ReminderSoundStore
import com.gamenotif.app.data.TaskRepository
import com.gamenotif.app.hoyolab.HoyolabApi
import com.gamenotif.app.hoyolab.HoyolabSync
import com.gamenotif.app.link.LinkAutoRefresh
import com.gamenotif.app.link.LinkConfig
import com.gamenotif.app.skport.SkportApi
import com.gamenotif.app.skport.SkportSync
import com.gamenotif.app.sync.SyncApi
import com.gamenotif.app.sync.SyncConfig
import com.gamenotif.app.sync.SyncEngine
import com.gamenotif.app.sync.SyncScheduler
import com.gamenotif.app.update.ApkDownloader
import com.gamenotif.app.update.ApkInstaller
import com.gamenotif.app.update.UpdateChecker
import com.gamenotif.app.update.UpdateConfig
import com.gamenotif.app.update.UpdateManager
import java.time.Instant

class AppContainer(private val context: Context) {
    val quietHours = QuietHours(context)
    val snoozeSettings = SnoozeSettings(context)
    val zoneSettings = ZoneSettings(context)
    val languageSettings = LanguageSettings(context)
    private val scheduler = AlarmScheduler(context, quietHours)
    private val database = AppDatabase.build(context)
    val sounds = ReminderSoundStore(context)
    private val channels = NotificationChannels(context, sounds).also { it.ensureDefault() }

    val notificationPrefs = NotificationPrefsRepository(database.notificationPrefsDao(), channels, sounds)
    val notifier = Notifier(context, channels, notificationPrefs, snoozeSettings) { database.taskDao().imagePath(it) }
    val repository = TaskRepository(database.taskDao(), scheduler, notificationPrefs)
    val images = ReminderImageStore(context)
    val syncConfig = SyncConfig(context)
    val syncEngine = SyncEngine(repository, syncConfig, SyncApi(syncConfig))
    val hoyolabConfig = LinkConfig(context, "hoyolab", "hoyolab_secure", "cookies")
    val hoyolabSync = HoyolabSync(repository, hoyolabConfig, HoyolabApi(), onTasksChanged = { requestSync() })
    val skportConfig = LinkConfig(context, "skport", "skport_secure", "account_token")
    val skportSync = SkportSync(repository, skportConfig, SkportApi { skportConfig.secret }, onTasksChanged = { requestSync() })
    val linkAutoRefreshes = listOf(
        LinkAutoRefresh(context, "HoYoLAB", { hoyolabConfig.isReady }) { hoyolabSync.sync() },
        LinkAutoRefresh(context, "SKPORT", { skportConfig.isReady }) { skportSync.sync() },
    )
    val updateManager = UpdateManager(context, UpdateConfig(context), UpdateChecker(), ApkDownloader(), ApkInstaller(context))
    val alarmHandler = AlarmHandler(repository, notifier, quietHours)
    val notificationActions = NotificationActions(repository, scheduler, notifier, SnoozeStore(context), quietHours)

    fun setLanguage(language: AppLanguage) {
        languageSettings.language = language
        channels.refreshNames()
    }

    // Every armed alarm was placed with the old window, so all of them are rebuilt.
    suspend fun saveQuietHours(window: QuietWindow, now: Instant) {
        quietHours.window = window
        alarmHandler.rescheduleAll(now)
        notificationActions.restoreSnoozes(now)
    }

    fun startSyncIfConfigured() = SyncScheduler.startIfConfigured(context, syncConfig)

    fun requestSync() = SyncScheduler.syncNow(context)
}
