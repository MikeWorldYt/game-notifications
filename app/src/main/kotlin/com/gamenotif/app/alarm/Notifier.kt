// Posts task reminders on a high-importance channel so they show while the phone is locked.
package com.gamenotif.app.alarm

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.database.SQLException
import android.net.Uri
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.gamenotif.app.R
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.app.data.NotificationPrefsRepository
import com.gamenotif.app.data.SnoozeSettings
import com.gamenotif.app.l10n.localized
import com.gamenotif.app.ui.MainActivity
import com.gamenotif.app.ui.durationText
import com.gamenotif.app.ui.labelRes
import com.gamenotif.core.Task
import com.gamenotif.core.TaskType
import java.time.Duration
import java.time.ZoneId

class Notifier(
    private val context: Context,
    private val channels: NotificationChannels,
    private val prefsRepository: NotificationPrefsRepository,
    private val snoozeSettings: SnoozeSettings,
    private val imagePath: suspend (taskId: String) -> String?,
) {
    suspend fun show(task: Task) {
        val text = context.localized()
        val builder = build(input(text, task, text.getString(R.string.time_now)), prefsFor(task.id), task.name, imageFor(task.id))
            .addAction(0, text.getString(R.string.notification_claimed), actionIntent(task.id, ActionReceiver.ACTION_CLAIMED))
        builder.addAction(
            0,
            text.getString(R.string.notification_remind_in, durationText(text, snoozeSettings.duration)),
            actionIntent(task.id, ActionReceiver.ACTION_SNOOZE),
        )
        post(task.id.hashCode(), builder)
    }

    // Shares the task's notification id so the real reminder replaces this heads-up.
    suspend fun showPreAlert(task: Task, remaining: Duration) {
        val text = context.localized()
        val inText = durationText(text, remaining)
        val title = text.getString(R.string.notification_pre_alert_title, task.name, inText)
        val builder = build(input(text, task, inText), prefsFor(task.id), title, imageFor(task.id))
        post(task.id.hashCode(), builder)
    }

    // Uses unsaved form settings and no action buttons, since there is no stored task behind it.
    fun showTest(input: TemplateInput, prefs: NotificationPrefs, imagePath: String?) =
        post(TEST_ID, build(input, prefs, input.task, imagePath))

    fun cancel(taskId: String) {
        NotificationManagerCompat.from(context).cancel(taskId.hashCode())
    }

    // A broken prefs read must not cost the reminder itself, so it degrades to the default look.
    private suspend fun prefsFor(taskId: String): NotificationPrefs = try {
        prefsRepository.get(taskId)
    } catch (e: SQLException) {
        Log.e(TAG, "Could not read notification prefs for $taskId", e)
        NotificationPrefs()
    }

    private suspend fun imageFor(taskId: String): String? = try {
        imagePath(taskId)
    } catch (e: SQLException) {
        Log.e(TAG, "Could not read the image of $taskId", e)
        null
    }

    private fun input(text: Context, task: Task, inText: String) =
        TemplateInput(task.game, task.name, text.getString(TaskType.of(task.params).labelRes()), task.nextFireAt, inText)

    private fun build(
        input: TemplateInput,
        prefs: NotificationPrefs,
        defaultTitle: String,
        image: String?,
    ): NotificationCompat.Builder {
        val values = NotificationTemplate.values(input, ZoneId.systemDefault())
        val title = NotificationTemplate.render(prefs.titleTemplate, values, defaultTitle, NotificationTemplate.TITLE_MAX)
        val body = NotificationTemplate.render(prefs.bodyTemplate, values, input.game, NotificationTemplate.BODY_MAX)
        val builder = baseBuilder(channels.channelFor(prefs), title, body)
        builder.applyCard(context.resources, input.game, image, prefs.useBannerImage, body)
        return builder
    }

    private fun baseBuilder(channelId: String, title: String, text: String): NotificationCompat.Builder {
        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
    }

    // areNotificationsEnabled covers both the runtime permission and the user switch.
    @SuppressLint("MissingPermission")
    private fun post(notificationId: Int, builder: NotificationCompat.Builder) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) {
            Log.w(TAG, "Notifications disabled, notification $notificationId not shown")
            return
        }
        manager.notify(notificationId, builder.build())
    }

    // Action and data keep the buttons of one task distinct; the request code keeps tasks apart.
    private fun actionIntent(taskId: String, action: String): PendingIntent {
        val intent = Intent(context, ActionReceiver::class.java)
            .setAction(action)
            .setData(Uri.parse("gamenotif://task/$taskId"))
        return PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val TAG = "Notifier"
        val TEST_ID = "gamenotif-test-notification".hashCode()
    }
}
