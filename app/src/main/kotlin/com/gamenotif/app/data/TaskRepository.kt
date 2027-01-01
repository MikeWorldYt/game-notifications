// Keeps stored tasks and their scheduled alarms in step.
package com.gamenotif.app.data

import android.util.Log
import com.gamenotif.app.alarm.AlarmScheduler
import com.gamenotif.core.NextFire
import com.gamenotif.core.Task
import com.gamenotif.core.TaskActions
import com.gamenotif.core.TaskFactory
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.util.UUID

class TaskRepository(
    private val dao: TaskDao,
    private val scheduler: AlarmScheduler,
    private val notificationPrefs: NotificationPrefsRepository,
) {
    fun observeTasks(): Flow<List<Task>> = dao.observeVisible().map { rows -> rows.map { it.toTask() } }

    fun observeImages(): Flow<Map<String, String>> = dao.observeImages().map { rows -> rows.associate { it.id to it.imagePath } }

    suspend fun imagePath(id: String): String? = dao.imagePath(id)

    suspend fun setImagePath(id: String, path: String?) = dao.setImagePath(id, path)

    fun observeSkipped(): Flow<Set<String>> = dao.observeSkipped().map { it.toSet() }

    suspend fun setSkipped(id: String, skipped: Boolean) = dao.setSkipped(id, skipped)

    suspend fun get(id: String): Task? = dao.get(id)?.toTask()

    suspend fun activeTasks(): List<Task> = dao.active().map { it.toTask() }

    suspend fun changedSince(since: Long): List<Task> = dao.changedSince(since).map { it.toTask() }

    suspend fun create(name: String, game: String, params: TaskParams, now: Instant): String {
        val task = TaskFactory.create(UUID.randomUUID().toString(), name, game, params, now)
        save(task)
        return task.id
    }

    suspend fun reopen(task: Task, now: Instant) {
        save(TaskActions.reopen(task, now))
        dao.setSkipped(task.id, false)
    }

    // Same id and a fresh updatedAt so the edit wins on sync; the next fire comes from the new params.
    suspend fun update(id: String, name: String, params: TaskParams, now: Instant): Boolean {
        val old = get(id)
        if (old == null || old.deleted) {
            Log.w(TAG, "Edit requested for missing task $id")
            return false
        }
        save(edited(old, name, params, now))
        return true
    }

    suspend fun claim(task: Task, now: Instant, rechargeValue: Long = 0) {
        save(TaskActions.claim(task, now, rechargeValue))
        dao.setSkipped(task.id, false)
    }

    suspend fun reschedule(task: Task, at: Instant) = save(TaskActions.schedule(task, at))

    suspend fun delete(id: String, now: Instant) {
        val task = get(id)
        if (task == null) {
            Log.w(TAG, "Delete requested for unknown task $id")
            return
        }
        save(task.copy(deleted = true, nextFireAt = null, updatedAt = now))
    }

    // Single write path: the alarm always mirrors the stored row, whether it came from the UI, an alarm or sync.
    // Tombstones from the UI or from sync both drop the local-only notification prefs.
    suspend fun save(task: Task) {
        rearm(task)
        // The domain Task has no image or skip flag, so stored values are carried over instead of being wiped by sync or edits.
        dao.upsert(task.toEntity().copy(imagePath = dao.imagePath(task.id), skipped = dao.skipped(task.id) ?: false))
        if (task.deleted) notificationPrefs.delete(task.id)
    }

    fun rearm(task: Task, after: Instant = Instant.now()) {
        val fireAt = task.nextFireAt
        if (!task.deleted && task.state == TaskState.ACTIVE && fireAt != null) {
            scheduler.schedule(task.id, fireAt, NextFire.preAlertAt(task, after))
        } else {
            scheduler.cancel(task.id)
        }
    }

    private fun edited(old: Task, name: String, params: TaskParams, now: Instant): Task {
        // A deadline marked done stays done when only its name changed.
        if (old.state == TaskState.COMPLETED && params == old.params) return old.copy(name = name, updatedAt = now)
        val oldParams = old.params
        // A cooldown with the same duration keeps running; a new duration starts over as if just claimed.
        val keepCooldown = params is TaskParams.Cooldown && oldParams is TaskParams.Cooldown &&
            oldParams.duration == params.duration && old.lastCompletedAt != null
        val lastCompletedAt = if (params is TaskParams.Cooldown && !keepCooldown) now else old.lastCompletedAt
        val active = old.copy(name = name, params = params, state = TaskState.ACTIVE, lastCompletedAt = lastCompletedAt, updatedAt = now)
        return TaskActions.schedule(active, now)
    }

    private companion object {
        const val TAG = "TaskRepository"
    }
}
