// Built-in games and the reminders each one usually needs; preset values only prefill the editable form.
package com.gamenotif.app.data.catalog

import com.gamenotif.core.TaskType
import java.time.Duration
import java.time.LocalTime

enum class ReminderKind(val taskType: TaskType) {
    DAILY_RESET(TaskType.RESET),
    COOLDOWN(TaskType.COOLDOWN),
    DEADLINE(TaskType.DEADLINE),
    RECHARGE(TaskType.RECHARGE),
    CUSTOM_TIMER(TaskType.DEADLINE),
}

data class GameServer(val label: String, val zoneId: String)

sealed interface PresetValues {
    // A null zone means the zone of the server picked in the form.
    data class ResetAt(val time: LocalTime, val zoneId: String? = null) : PresetValues

    data class CooldownFor(val duration: Duration) : PresetValues

    data class RechargeTo(val cap: Long, val secondsPerUnit: Long, val targetPercent: Int) : PresetValues

    // Monthly day and time in server time; without them the user picks the date.
    data class DeadlineAt(val dayOfMonth: Int? = null, val time: LocalTime? = null, val zoneId: String? = null) : PresetValues
}

data class GamePreset(
    val id: String,
    val kind: ReminderKind,
    val title: String,
    val description: String,
    val verified: Boolean,
    val values: PresetValues? = null,
    val nameHints: List<String> = emptyList(),
)

data class CatalogGame(
    val id: String,
    val name: String,
    val accent: Long,
    val presets: List<GamePreset>,
    val servers: List<GameServer> = emptyList(),
)

object GameCatalog {
    val games: List<CatalogGame> = listOf(BLUE_ARCHIVE, WPLACE, GENSHIN_IMPACT, UMA_MUSUME, ARKNIGHTS_ENDFIELD)

    private val customTimer = GamePreset(
        id = "custom-timer",
        kind = ReminderKind.CUSTOM_TIMER,
        title = "Custom timer",
        description = "Count down to a launch, livestream or banner",
        verified = true,
        nameHints = listOf("Game launch", "Livestream", "Character banner"),
    )

    // Offered for games outside the catalog, so they start empty like the old free form.
    private val genericPresets = listOf(
        GamePreset("generic-reset", ReminderKind.DAILY_RESET, "Daily reset", "Fires every day at a set time", verified = true),
        GamePreset("generic-cooldown", ReminderKind.COOLDOWN, "Claim cooldown", "Restarts each time you claim", verified = true),
        GamePreset("generic-deadline", ReminderKind.DEADLINE, "Deadline", "Alerts before an end date", verified = true),
        GamePreset("generic-recharge", ReminderKind.RECHARGE, "Recharge", "Tells you when a resource reaches a target", verified = true),
    )

    fun find(id: String?): CatalogGame? = games.firstOrNull { it.id == id }

    fun byName(name: String): CatalogGame? = games.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    fun presetsFor(game: CatalogGame?): List<GamePreset> = (game?.presets ?: genericPresets) + customTimer
}
