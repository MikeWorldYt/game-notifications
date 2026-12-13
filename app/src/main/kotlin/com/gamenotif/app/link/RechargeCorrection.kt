// Writes a value read from a game account into a recharge reminder through the repository, only when it really differs.
package com.gamenotif.app.link

import com.gamenotif.app.data.TaskRepository
import com.gamenotif.core.NextFire
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import java.time.Instant

suspend fun TaskRepository.correctRecharge(
    task: Task,
    value: Long,
    now: Instant,
    cap: Long? = null,
    valueAt: Instant = now,
): Boolean {
    val params = task.params as? TaskParams.Recharge ?: return false
    val newCap = cap?.takeIf { it > 0 } ?: params.cap
    val current = value.coerceIn(0, newCap)
    // Only a real difference is written, so opening the app does not bump updatedAt and push a sync each time.
    if (newCap == params.cap && NextFire.rechargeValueAt(params, now) == current) return false
    // A full-cap target follows the new cap; any other target is only clamped to it.
    val target = if (params.target == params.cap) newCap else params.target.coerceAtMost(newCap)
    val corrected = params.copy(cap = newCap, current = current, currentAt = valueAt, target = target)
    return update(task.id, task.name, corrected, now)
}
