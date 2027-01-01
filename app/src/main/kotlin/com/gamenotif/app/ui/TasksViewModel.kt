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
import com.gamenotif.app.data.ImageCrop
import com.gamenotif.app.data.NotificationPrefs
import android.net.Uri
import com.gamenotif.core.Task
import com.gamenotif.core.TaskCycle
import com.gamenotif.core.TaskParams
import com.gamenotif.core.TaskState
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

    val images: StateFlow<Map<String, String>> = container.repository.observeImages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val skipped: StateFlow<Set<String>> = container.repository.observeSkipped()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val autoLeaver = AutoLeaver(
        viewModelScope,
        canLeave = { id -> container.repository.get(id)?.let { !it.deleted && it.state == TaskState.COMPLETED } == true },
        hide = { id -> writes.withLock { container.repository.setSkipped(id, true) } },
    )

    val graced: StateFlow<Set<String>> = autoLeaver.graced

    val leaving: StateFlow<Set<String>> = autoLeaver.leaving

    // Deleting drops the local notification prefs, so they are kept here for a later undo.
    private val deletedPrefs = mutableMapOf<String, NotificationPrefs>()

    // A fast Undo must not run before the delete or claim it reverts has finished writing.
    private val writes = Mutex()

    fun create(name: String, game: String, params: TaskParams, prefs: NotificationPrefs, imagePath: String?) =
        launchLogged(TAG, "create task") {
            val id = container.repository.create(name, game, params, Instant.now())
            if (imagePath != null) container.repository.setImagePath(id, imagePath)
            container.notificationPrefs.save(id, prefs)
            container.requestSync()
        }

    // A missing or failed read returns null so the edit screen closes instead of saving over unknown prefs.
    suspend fun loadForEdit(id: String): EditSnapshot? = try {
        container.repository.get(id)?.takeUnless { it.deleted }?.let {
            EditSnapshot(it, container.notificationPrefs.get(id), container.repository.imagePath(id))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Failed to load task $id for edit", e)
        null
    }

    fun update(
        id: String,
        name: String,
        params: TaskParams,
        prefs: NotificationPrefs,
        image: ImageChange,
        onSaved: () -> Unit,
    ) = launchLogged(TAG, "update task") {
            autoLeaver.cancel(id)
            val saved = writes.withLock {
                container.repository.update(id, name, params, Instant.now()).also { ok ->
                    if (!ok) return@also
                    container.notificationPrefs.save(id, prefs)
                    if (image.current != image.original) {
                        container.repository.setImagePath(id, image.current)
                        container.images.delete(image.original)
                    }
                }
            }
            if (!saved) return@launchLogged
            container.requestSync()
            onSaved()
        }

    fun delete(id: String) = launchLogged(TAG, "delete task") {
        autoLeaver.cancel(id)
        writes.withLock {
            deletedPrefs[id] = container.notificationPrefs.get(id)
            container.repository.delete(id, Instant.now())
        }
        container.requestSync()
    }

    // Copies the pick off the main thread; the replaced staged file is dropped, the stored original stays until saved.
    fun stageImage(uri: Uri, staged: String?, original: String?, onStaged: (String) -> Unit) =
        launchLogged(TAG, "import image") {
            val path = container.images.import(uri)
            if (staged != original) container.images.delete(staged)
            onStaged(path)
        }

    // Reframing writes a new file pair, so a stored original is only dropped by the save that replaces it.
    fun reframeImage(staged: String, original: String?, crop: ImageCrop, onDone: (String) -> Unit) =
        launchLogged(TAG, "reframe image") {
            val path = container.images.reframe(staged, crop)
            if (staged != original) container.images.delete(staged)
            onDone(path)
        }

    fun discardStaged(staged: String?, original: String?) = launchLogged(TAG, "discard image") {
        if (staged != original) container.images.delete(staged)
    }

    fun pruneSounds() = launchLogged(TAG, "prune sounds") { container.notificationPrefs.pruneSounds() }

    // Called once the undo window is gone; a task restored or re-synced meanwhile keeps its image.
    fun purgeImage(id: String) = launchLogged(TAG, "purge image") {
        writes.withLock {
            if (container.repository.get(id)?.deleted != true) return@withLock
            container.images.delete(container.repository.imagePath(id))
            container.repository.setImagePath(id, null)
        }
    }

    // Same path as the notification's Claimed action, so the shade entry and snooze are cleared too.
    fun claim(id: String, rechargeValue: Long = 0) = launchLogged(TAG, "claim task") {
        writes.withLock {
            if (isLocked(id)) return@launchLogged
            container.notificationActions.onClaimed(id, Instant.now(), rechargeValue)
        }
        autoLeaver.schedule(id)
        container.requestSync()
    }

    // Marked done like the check button but without the grace; only a finished one-off task is hidden from home.
    fun skip(id: String, rechargeValue: Long = 0) = launchLogged(TAG, "skip task") {
        autoLeaver.cancel(id)
        writes.withLock {
            if (isLocked(id)) return@launchLogged
            container.notificationActions.onClaimed(id, Instant.now(), rechargeValue)
            if (container.repository.get(id)?.state == TaskState.COMPLETED) container.repository.setSkipped(id, true)
        }
        container.requestSync()
    }

    private suspend fun isLocked(id: String): Boolean {
        val task = container.repository.get(id) ?: return false
        val recurring = task.params is TaskParams.Reset || task.params is TaskParams.Cooldown
        return recurring && TaskCycle.isDone(task, Instant.now())
    }

    fun reopen(id: String) = launchLogged(TAG, "reopen task") {
        autoLeaver.cancel(id)
        writes.withLock {
            val task = container.repository.get(id)?.takeUnless { it.deleted } ?: return@withLock
            container.notificationActions.onReopened(id)
            container.repository.reopen(task, Instant.now())
        }
        container.requestSync()
    }

    fun unskip(id: String) = launchLogged(TAG, "unskip task") {
        autoLeaver.cancel(id)
        writes.withLock { container.repository.setSkipped(id, false) }
    }

    // Bumping updatedAt makes the restore win over the delete tombstone on sync.
    fun restore(task: Task) = launchLogged(TAG, "restore task") {
        autoLeaver.cancel(task.id)
        writes.withLock {
            container.repository.save(task.copy(deleted = false, updatedAt = Instant.now()))
            container.repository.setSkipped(task.id, false)
            deletedPrefs.remove(task.id)?.let { container.notificationPrefs.save(task.id, it) }
        }
        container.requestSync()
    }

    // Exact alarms are dropped silently if the permission is revoked, so rebuild on each resume.
    fun resync() = launchLogged(TAG, "resync alarms") { container.alarmHandler.rescheduleAll(Instant.now()) }

    class EditSnapshot(val task: Task, val prefs: NotificationPrefs, val imagePath: String?)

    class ImageChange(val original: String?, val current: String?)

    companion object {
        private const val TAG = "TasksViewModel"

        val Factory = viewModelFactory {
            initializer { TasksViewModel((this[APPLICATION_KEY] as GameNotifApp).container) }
        }
    }
}
