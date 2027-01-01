// Two-way sync of the tasks table with the server, latest updated_at wins.
package com.gamenotif.app.sync

import android.util.Log
import com.gamenotif.app.R
import com.gamenotif.app.data.TaskRepository
import com.gamenotif.app.l10n.UiText
import com.gamenotif.core.TaskSync
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException

class SyncEngine(
    private val repository: TaskRepository,
    private val config: SyncConfig,
    private val api: SyncApi,
) {
    suspend fun sync(): SyncResult {
        if (!config.isConfigured) return SyncResult.NotConfigured
        return try {
            withContext(Dispatchers.IO) { run() }
        } catch (e: SyncException) {
            failure(e, UiText(R.string.sync_failed_http, listOf(e.code)))
        } catch (e: IOException) {
            failure(e)
        } catch (e: JSONException) {
            failure(e)
        } catch (e: IllegalArgumentException) {
            failure(e)
        }
    }

    private suspend fun run(): SyncResult {
        // Taken before any read so edits made while syncing are pushed next time.
        val startedAt = System.currentTimeMillis()
        val since = config.lastSyncAt
        val outgoing = repository.changedSince(since)
        var pulled = 0
        if (outgoing.isNotEmpty()) pulled += apply(api.push(outgoing.map { it.toDto() }))
        pulled += apply(api.pull(since))
        config.lastSyncAt = startedAt
        return SyncResult.Success(pulled = pulled, pushed = outgoing.size)
    }

    // Returns how many rows actually changed locally.
    private suspend fun apply(remote: List<TaskDto>): Int {
        var changed = 0
        for (dto in remote) {
            val incoming = dto.toTask()
            val local = repository.get(incoming.id)
            if (local == incoming || TaskSync.resolveOnClient(local, incoming) !== incoming) continue
            repository.save(incoming)
            changed++
        }
        return changed
    }

    private fun failure(
        e: Exception,
        message: UiText = UiText(R.string.sync_failed, listOf(e.message ?: e::class.java.simpleName)),
    ): SyncResult.Failure {
        Log.w(TAG, "Sync failed", e)
        return SyncResult.Failure(message)
    }

    private companion object {
        const val TAG = "SyncEngine"
    }
}
