// Corrects Arknights: Endfield sanity reminders (current value and Authority Level cap) from SKPORT.
package com.gamenotif.app.skport

import com.gamenotif.app.data.TaskRepository
import com.gamenotif.app.link.LinkConfig
import com.gamenotif.app.link.LinkRunner
import com.gamenotif.app.link.correctRecharge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.Instant

class SkportSync(
    private val repository: TaskRepository,
    config: LinkConfig,
    private val api: SkportApi,
    private val onTasksChanged: () -> Unit,
) {
    private val runner = LinkRunner(
        config, TAG, "Paste your SKPORT ACCOUNT_TOKEN first", SkportError.NETWORK.message, SkportError.UNEXPECTED.message,
    )

    // Logs in and finds the Endfield character only, without touching any reminder.
    suspend fun test(): String = runner.guard {
        withContext(Dispatchers.IO) { api.role() }
        "Connected: Arknights: Endfield character found"
    }

    // Returns how many reminders changed; failures are kept as the last status and never thrown.
    suspend fun sync(): Int {
        var updated = 0
        runner.guard {
            val targets = repository.observeTasks().first().filter(EndfieldSanity::matches)
            if (targets.isEmpty()) return@guard "No Arknights: Endfield sanity reminder to update"
            val stamina = withContext(Dispatchers.IO) { api.stamina(api.role()) }
            val now = Instant.now()
            val valueAt = EndfieldSanity.valueAt(stamina, now)
            updated = targets.count { repository.correctRecharge(it, stamina.current, now, stamina.max, valueAt) }
            "Synced: $updated reminder(s) updated"
        }
        if (updated > 0) onTasksChanged()
        return updated
    }

    private companion object {
        const val TAG = "SkportSync"
    }
}
