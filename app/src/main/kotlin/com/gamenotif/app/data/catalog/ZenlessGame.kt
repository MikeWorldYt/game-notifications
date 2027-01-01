// Zenless Zone Zero presets and regional servers.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt

// Etc/GMT ids have the sign inverted: Etc/GMT+5 is UTC-5. Fixed offsets because these servers ignore DST.
private val AMERICA = GameServer(R.string.server_america, "Etc/GMT+5")
private val EUROPE = GameServer(R.string.server_europe, "Etc/GMT-1")
private val ASIA = GameServer(R.string.server_asia, "Etc/GMT-8")
private val TW_HK_MO = GameServer(R.string.server_tw_hk_mo, "Etc/GMT-8")

val ZENLESS_ZONE_ZERO = CatalogGame(
    id = "zenless-zone-zero",
    name = "Zenless Zone Zero",
    accent = 0xFFFFB300,
    servers = listOf(AMERICA, EUROPE, ASIA, TW_HK_MO),
    presets = listOf(
        GamePreset(
            "zzz-daily", ReminderKind.DAILY_RESET, R.string.preset_daily_reset, R.string.zzz_daily_desc,
            verified = false, values = ResetAt(SERVER_RESET),
        ),
        GamePreset(
            "zzz-battery", ReminderKind.RECHARGE, R.string.zzz_battery, R.string.zzz_battery_desc,
            verified = true, values = RechargeTo(cap = 240, secondsPerUnit = 360, targetPercent = 100),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 server date.
        GamePreset(
            "zzz-weekly", ReminderKind.DEADLINE, R.string.preset_weekly_reset, R.string.zzz_weekly_desc,
            verified = false,
        ),
        // The Critical Node rotation has no fixed calendar day, so the user picks the date.
        GamePreset(
            "zzz-shiyu", ReminderKind.DEADLINE, R.string.zzz_shiyu, R.string.zzz_shiyu_desc,
            verified = false,
        ),
        GamePreset("zzz-event", ReminderKind.DEADLINE, R.string.zzz_event, R.string.preset_finish_tasks_desc, verified = true),
        GamePreset("zzz-banner", ReminderKind.CUSTOM_TIMER, R.string.preset_banner_ends, R.string.preset_pull_character_desc, verified = true),
    ),
)
