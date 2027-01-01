// Corrects the current value of Genshin resin and ZZZ battery reminders from HoYoLAB Real-Time Notes.
package com.gamenotif.app.hoyolab

import com.gamenotif.app.data.TaskRepository
import com.gamenotif.app.link.LinkConfig
import com.gamenotif.app.link.LinkMessage
import com.gamenotif.app.link.LinkRunner
import com.gamenotif.app.link.LinkStatus
import com.gamenotif.app.link.correctRecharge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.Instant

class HoyolabSync(
    private val repository: TaskRepository,
    private val config: LinkConfig,
    private val api: HoyolabApi,
    private val onTasksChanged: () -> Unit,
) {
    private val runner = LinkRunner(
        config, TAG, LinkMessage.HOYOLAB_MISSING, HoyolabError.NETWORK.message, HoyolabError.UNEXPECTED.message,
    )

    // Reads the account's games only, without touching any reminder.
    suspend fun test(): LinkStatus = runner.guard {
        val games = withContext(Dispatchers.IO) { api.roles(config.secret) }.map { it.game }.distinct()
        if (games.isEmpty()) throw HoyolabException(HoyolabError.NO_ACCOUNT)
        LinkStatus(LinkMessage.HOYOLAB_CONNECTED, games.joinToString { it.label })
    }

    // Returns how many reminders changed; failures are kept as the last status and never thrown.
    suspend fun sync(): Int {
        var updated = 0
        runner.guard {
            val targets = repository.observeTasks().first().mapNotNull { task -> HoyolabGame.of(task)?.let { it to task } }
            if (targets.isEmpty()) return@guard LinkStatus(LinkMessage.HOYOLAB_NO_TARGET)
            val roles = withContext(Dispatchers.IO) { api.roles(config.secret) }
            var firstError: HoyolabException? = null
            for ((game, tasks) in targets.groupBy({ it.first }, { it.second })) {
                val role = roles.firstOrNull { it.game == game } ?: continue
                try {
                    val value = withContext(Dispatchers.IO) { api.current(role, config.secret) }
                    updated += tasks.count { repository.correctRecharge(it, value, Instant.now()) }
                } catch (e: HoyolabException) {
                    firstError = firstError ?: e
                }
            }
            firstError?.let { throw it }
            if (roles.none { role -> targets.any { it.first == role.game } }) throw HoyolabException(HoyolabError.NO_ACCOUNT)
            LinkStatus(LinkMessage.SYNCED, updated.toString())
        }
        if (updated > 0) onTasksChanged()
        return updated
    }

    private companion object {
        const val TAG = "HoyolabSync"
    }
}
