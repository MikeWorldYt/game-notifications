// Survives configuration changes so a save started on the create screen is not cancelled.
package com.gamenotif.app.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.gamenotif.app.AppContainer
import com.gamenotif.app.GameNotifApp
import com.gamenotif.app.data.NotificationPrefs
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

class TasksViewModel(private val container: AppContainer) : ViewModel() {
    val tasks: StateFlow<List<Task>> = container.repository.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Deleting drops the local notification prefs, so they are kept here for a later undo.
    private val deletedPrefs = mutableMapOf<String, NotificationPrefs>()

    // A fast Undo must not run before the delete or claim it reverts has finished writing.
    private val writes = Mutex()

    fun create(name: String, game: String, params: TaskParams, prefs: NotificationPrefs) = launchLogged(TAG, "create task") {
        val id = container.repository.create(name, game, params, Instant.now())
        container.notificationPrefs.save(id, prefs)
        container.requestSync()
    }

    // A missing or failed read returns null so the edit screen closes instead of saving over unknown prefs.
    suspend fun loadForEdit(id: String): Pair<Task, NotificationPrefs>? = try {
        container.repository.get(id)?.takeUnless { it.deleted }?.let { it to container.notificationPrefs.get(id) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to load task $id for edit", e)
        null
    }

    fun update(id: String, name: String, params: TaskParams, prefs: NotificationPrefs, onSaved: () -> Unit) =
        launchLogged(TAG, "update task") {
            val saved = writes.withLock {
                container.repository.update(id, name, params, Instant.now()).also { ok ->
                    if (ok) container.notificationPrefs.save(id, prefs)
                }
            }
            if (!saved) return@launchLogged
            container.requestSync()
            onSaved()
        }

    fun delete(id: String) = launchLogged(TAG, "delete task") {
        writes.withLock {
            deletedPrefs[id] = container.notificationPrefs.get(id)
            container.repository.delete(id, Instant.now())
        }
        container.requestSync()
    }

    // Same path as the notification's Claimed action, so the shade entry and snooze are cleared too.
    fun claim(id: String) = launchLogged(TAG, "claim task") {
        writes.withLock { container.notificationActions.onClaimed(id, Instant.now()) }
        container.requestSync()
    }

    // Bumping updatedAt makes the restore win over the delete tombstone on sync.
    fun restore(task: Task) = launchLogged(TAG, "restore task") {
        writes.withLock {
            container.repository.save(task.copy(deleted = false, updatedAt = Instant.now()))
            deletedPrefs.remove(task.id)?.let { container.notificationPrefs.save(task.id, it) }
        }
        container.requestSync()
    }

    // Exact alarms are dropped silently if the permission is revoked, so rebuild on each resume.
    fun resync() = launchLogged(TAG, "resync alarms") { container.alarmHandler.rescheduleAll(Instant.now()) }

    companion object {
        private const val TAG = "TasksViewModel"

        val Factory = viewModelFactory {
            initializer { TasksViewModel((this[APPLICATION_KEY] as GameNotifApp).container) }
        }
    }
}
