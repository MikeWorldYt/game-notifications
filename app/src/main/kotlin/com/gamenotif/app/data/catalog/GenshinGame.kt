// Genshin Impact presets and regional servers.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.CooldownFor
import com.gamenotif.app.data.catalog.PresetValues.DeadlineAt
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.Duration

// Etc/GMT ids have the sign inverted: Etc/GMT+5 is UTC-5. Fixed offsets because these servers ignore DST.
private val AMERICA = GameServer(R.string.server_america, "Etc/GMT+5")
private val EUROPE = GameServer(R.string.server_europe, "Etc/GMT-1")
private val ASIA = GameServer(R.string.server_asia, "Etc/GMT-8")
private val TW_HK_MO = GameServer(R.string.server_tw_hk_mo, "Etc/GMT-8")

val GENSHIN_IMPACT = CatalogGame(
    id = "genshin-impact",
    name = "Genshin Impact",
    accent = 0xFF5C6BC0,
    servers = listOf(AMERICA, EUROPE, ASIA, TW_HK_MO),
    presets = listOf(
        GamePreset(
            "genshin-daily", ReminderKind.DAILY_RESET, R.string.genshin_daily, R.string.genshin_daily_desc,
            verified = false, values = ResetAt(SERVER_RESET),
        ),
        GamePreset(
            "genshin-resin", ReminderKind.RECHARGE, R.string.genshin_resin, R.string.genshin_resin_desc,
            verified = true, values = RechargeTo(cap = 200, secondsPerUnit = 480, targetPercent = 100),
        ),
        GamePreset(
            "genshin-transformer", ReminderKind.COOLDOWN, R.string.genshin_transformer, R.string.genshin_transformer_desc,
            verified = false, values = CooldownFor(Duration.ofDays(6).plusHours(22)),
        ),
        GamePreset(
            "genshin-realm", ReminderKind.RECHARGE, R.string.genshin_realm, R.string.genshin_realm_desc,
            verified = false, values = RechargeTo(cap = 2_400, secondsPerUnit = 120, targetPercent = 100),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 server date.
        GamePreset(
            "genshin-weekly", ReminderKind.DEADLINE, R.string.preset_weekly_reset, R.string.genshin_weekly_desc,
            verified = false,
        ),
        GamePreset("genshin-pass", ReminderKind.DEADLINE, R.string.genshin_pass, R.string.preset_finish_tasks_desc, verified = true),
        GamePreset(
            "genshin-abyss", ReminderKind.DEADLINE, R.string.genshin_abyss, R.string.genshin_abyss_desc,
            verified = false, values = DeadlineAt(16, SERVER_RESET),
        ),
        GamePreset(
            "genshin-theater", ReminderKind.DEADLINE, R.string.genshin_theater, R.string.genshin_theater_desc,
            verified = false, values = DeadlineAt(1, SERVER_RESET),
        ),
    ),
)
