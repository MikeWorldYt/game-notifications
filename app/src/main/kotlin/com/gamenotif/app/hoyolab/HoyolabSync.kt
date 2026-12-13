// Corrects the current value of Genshin resin and ZZZ battery reminders from HoYoLAB Real-Time Notes.
package com.gamenotif.app.hoyolab

import android.util.Log
import com.gamenotif.app.data.TaskRepository
import com.gamenotif.core.NextFire
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.time.Instant

class HoyolabSync(
    private val repository: TaskRepository,
    private val config: HoyolabConfig,
    private val api: HoyolabApi,
    private val onTasksChanged: () -> Unit,
) {
    private val running = Mutex()

    // Reads the account's games only, without touching any reminder.
    suspend fun test(): String = guarded {
        val games = withContext(Dispatchers.IO) { api.roles(config.cookies) }.map { it.game }.distinct()
        if (games.isEmpty()) throw HoyolabException(HoyolabError.NO_ACCOUNT)
        "Connected: ${games.joinToString { it.label }}"
    }

    // Returns how many reminders changed; failures are kept as the last status and never thrown.
    suspend fun sync(): Int {
        var updated = 0
        guarded {
            val targets = repository.observeTasks().first().mapNotNull { task -> HoyolabGame.of(task)?.let { it to task } }
            if (targets.isEmpty()) return@guarded "No Genshin resin or ZZZ battery reminder to update"
            val roles = withContext(Dispatchers.IO) { api.roles(config.cookies) }
            var firstError: HoyolabException? = null
            for ((game, tasks) in targets.groupBy({ it.first }, { it.second })) {
                val role = roles.firstOrNull { it.game == game } ?: continue
                try {
                    val value = withContext(Dispatchers.IO) { api.current(role, config.cookies) }
                    updated += tasks.count { correct(it, value) }
                } catch (e: HoyolabException) {
                    firstError = firstError ?: e
                }
            }
            firstError?.let { throw it }
            if (roles.none { role -> targets.any { it.first == role.game } }) throw HoyolabException(HoyolabError.NO_ACCOUNT)
            "Synced: $updated reminder(s) updated"
        }
        if (updated > 0) onTasksChanged()
        return updated
    }

    private suspend fun correct(task: Task, value: Long): Boolean {
        val params = task.params as? TaskParams.Recharge ?: return false
        val now = Instant.now()
        val current = value.coerceIn(0, params.cap)
        // Only a real difference is written, so opening the app does not bump updatedAt and push a sync each time.
        if (NextFire.rechargeValueAt(params, now) == current) return false
        return repository.update(task.id, task.name, params.copy(current = current, currentAt = now), now)
    }

    private suspend fun guarded(block: suspend () -> String): String = running.withLock {
        if (!config.hasCookies) return@withLock "Paste your HoYoLAB cookies first".also { config.lastStatus = it }
        val status = try {
            block().also { config.lastSyncAt = System.currentTimeMillis() }
        } catch (e: HoyolabException) {
            failure(e.error, e)
        } catch (e: IOException) {
            failure(HoyolabError.NETWORK, e)
        } catch (e: JSONException) {
            failure(HoyolabError.UNEXPECTED, e)
        }
        config.lastStatus = status
        status
    }

    // Only the error kind and class are logged; exception text could carry request details.
    private fun failure(error: HoyolabError, e: Exception): String {
        Log.w(TAG, "HoYoLAB read failed: ${error.name} (${e::class.java.simpleName})")
        return if (e is HoyolabException) e.message.orEmpty() else error.message
    }

    private companion object {
        const val TAG = "HoyolabSync"
    }
}
