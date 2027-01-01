// Built-in games and the reminders each one usually needs; preset values only prefill the editable form.
package com.gamenotif.app.data.catalog

import androidx.annotation.StringRes
import com.gamenotif.app.R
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

data class GameServer(@StringRes val label: Int, val zoneId: String)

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
    @StringRes val title: Int,
    @StringRes val description: Int,
    val verified: Boolean,
    val values: PresetValues? = null,
    val nameHints: List<Int> = emptyList(),
)

data class CatalogGame(
    val id: String,
    val name: String,
    val accent: Long,
    val presets: List<GamePreset>,
    val servers: List<GameServer> = emptyList(),
)

object GameCatalog {
    val games: List<CatalogGame> = CATALOG_GAMES

    private val customTimer = GamePreset(
        id = "custom-timer",
        kind = ReminderKind.CUSTOM_TIMER,
        title = R.string.preset_custom_timer,
        description = R.string.preset_custom_timer_desc,
        verified = true,
        nameHints = listOf(R.string.hint_game_launch, R.string.hint_livestream, R.string.hint_character_banner),
    )

    // Offered for games outside the catalog, so they start empty like the old free form.
    private val genericPresets = listOf(
        GamePreset("generic-reset", ReminderKind.DAILY_RESET, R.string.preset_daily_reset, R.string.preset_generic_daily_desc, verified = true),
        GamePreset("generic-cooldown", ReminderKind.COOLDOWN, R.string.preset_generic_cooldown, R.string.preset_generic_cooldown_desc, verified = true),
        GamePreset("generic-deadline", ReminderKind.DEADLINE, R.string.type_deadline, R.string.preset_generic_deadline_desc, verified = true),
        GamePreset("generic-recharge", ReminderKind.RECHARGE, R.string.type_recharge, R.string.preset_generic_recharge_desc, verified = true),
    )

    fun find(id: String?): CatalogGame? = games.firstOrNull { it.id == id }

    fun byName(name: String): CatalogGame? = games.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    fun presetsFor(game: CatalogGame?): List<GamePreset> = (game?.presets ?: genericPresets) + customTimer
}
