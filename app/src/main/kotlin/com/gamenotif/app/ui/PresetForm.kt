// Turns a catalog preset into the editable create form and keeps server-dependent fields in step with the picked server.
package com.gamenotif.app.ui

import com.gamenotif.app.data.catalog.CatalogGame
import com.gamenotif.app.data.catalog.GameCatalog
import com.gamenotif.app.data.catalog.GamePreset
import com.gamenotif.app.data.catalog.GameServer
import com.gamenotif.app.data.catalog.PresetValues
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private val HOUR_MINUTE: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

// Catalog-less games and hint-driven timers start unnamed so the user names them.
fun GamePreset.toForm(
    defaultName: String,
    game: CatalogGame?,
    gameName: String,
    server: GameServer?,
    defaultZone: String,
    now: Instant,
): TaskForm =
    TaskForm(
        name = if (game == null || nameHints.isNotEmpty()) "" else defaultName,
        game = gameName,
        type = kind.taskType,
        resetZone = defaultZone,
        preAlertMinutes = listOf(DEFAULT_PRE_ALERT_MINUTES),
    ).withValues(values, server, now)

// A catalog game's recharge rate is a game constant, so a stored rate matching one of them is not editable.
fun Task.usesCatalogRate(): Boolean {
    val rate = (params as? TaskParams.Recharge)?.secondsPerUnit ?: return false
    return GameCatalog.byName(game)?.presets.orEmpty().any { (it.values as? PresetValues.RechargeTo)?.secondsPerUnit == rate }
}

// Same idea for a catalog reset: its time and server zone are game facts, so they are not shown for editing.
fun Task.usesCatalogReset(): Boolean {
    val reset = params as? TaskParams.Reset ?: return false
    val game = GameCatalog.byName(game) ?: return false
    return game.presets.any { preset ->
        val values = preset.values as? PresetValues.ResetAt ?: return@any false
        val zones = values.zoneId?.let(::listOf) ?: game.servers.map { it.zoneId }
        values.time == reset.time && reset.zone.id in zones
    }
}

// A reset keeps the user's edited time and only moves zone; a monthly deadline is recomputed for the new server.
fun TaskForm.withServer(values: PresetValues?, server: GameServer, now: Instant): TaskForm = when {
    !values.usesServer() -> this
    values is PresetValues.ResetAt -> copy(resetZone = server.zoneId)
    else -> withValues(values, server, now)
}

fun PresetValues?.usesServer(): Boolean = when (this) {
    is PresetValues.ResetAt -> zoneId == null
    is PresetValues.DeadlineAt -> zoneId == null && dayOfMonth != null && time != null
    else -> false
}

// Picks the server whose offset is closest to the phone's, as a likely match for the player's region.
fun defaultServerIndex(servers: List<GameServer>, now: Instant): Int {
    val local = ZoneId.systemDefault().rules.getOffset(now).totalSeconds
    val best = servers.minByOrNull { abs(ZoneId.of(it.zoneId).rules.getOffset(now).totalSeconds - local) }
    return servers.indexOf(best).coerceAtLeast(0)
}

private fun TaskForm.withValues(values: PresetValues?, server: GameServer?, now: Instant): TaskForm = when (values) {
    null -> this
    is PresetValues.ResetAt -> copy(
        resetTime = values.time.format(HOUR_MINUTE),
        resetZone = values.zoneId ?: server?.zoneId ?: resetZone,
    )
    is PresetValues.CooldownFor -> copy(
        cooldownHours = values.duration.toHours().toString(),
        cooldownMinutes = (values.duration.toMinutes() % 60).toString(),
    )
    is PresetValues.RechargeTo -> copy(
        rechargeCap = values.cap.toString(),
        rechargeSecondsPerUnit = values.secondsPerUnit.toString(),
        rechargeTarget = "${values.targetPercent}%",
    )
    is PresetValues.DeadlineAt -> {
        val zone = (values.zoneId ?: server?.zoneId)?.let(ZoneId::of)
        val local = if (values.dayOfMonth != null && values.time != null && zone != null) {
            nextMonthly(values.dayOfMonth, values.time, zone, now)
        } else {
            null
        }
        if (local == null) this else copy(deadlineDate = local.toLocalDate().toString(), deadlineTime = local.format(HOUR_MINUTE))
    }
}

// Server-time moment shown in the phone's zone, because the deadline form is entered in local time.
private fun nextMonthly(dayOfMonth: Int, time: LocalTime, zone: ZoneId, now: Instant): LocalDateTime {
    val thisMonth = now.atZone(zone).toLocalDate().withDayOfMonth(dayOfMonth).atTime(time).atZone(zone)
    val next = if (thisMonth.toInstant().isAfter(now)) thisMonth else thisMonth.plusMonths(1)
    return next.withZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
}
