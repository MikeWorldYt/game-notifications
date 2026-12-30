// Zenless Zone Zero presets and regional servers.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt

// Etc/GMT ids have the sign inverted: Etc/GMT+5 is UTC-5. Fixed offsets because these servers ignore DST.
private val AMERICA = GameServer("America (UTC-5)", "Etc/GMT+5")
private val EUROPE = GameServer("Europe (UTC+1)", "Etc/GMT-1")
private val ASIA = GameServer("Asia (UTC+8)", "Etc/GMT-8")
private val TW_HK_MO = GameServer("TW, HK, MO (UTC+8)", "Etc/GMT-8")

val ZENLESS_ZONE_ZERO = CatalogGame(
    id = "zenless-zone-zero",
    name = "Zenless Zone Zero",
    accent = 0xFFFFB300,
    servers = listOf(AMERICA, EUROPE, ASIA, TW_HK_MO),
    presets = listOf(
        GamePreset(
            "zzz-daily", ReminderKind.DAILY_RESET, "Daily reset", "Daily activity, free coffee and missions reset at 04:00 server time",
            verified = false, values = ResetAt(SERVER_RESET),
        ),
        GamePreset(
            "zzz-battery", ReminderKind.RECHARGE, "Battery Charge", "1 charge every 6 min, capacity 240",
            verified = true, values = RechargeTo(cap = 240, secondsPerUnit = 360, targetPercent = 100),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 server date.
        GamePreset(
            "zzz-weekly", ReminderKind.DEADLINE, "Weekly reset", "Weekly bosses and Hollow Zero reset Mondays 04:00 server time",
            verified = false,
        ),
        // The Critical Node rotation has no fixed calendar day, so the user picks the date.
        GamePreset(
            "zzz-shiyu", ReminderKind.DEADLINE, "Shiyu Defense reset", "Critical Node resets on a multi-week cycle; sources conflict, check the in-game timer",
            verified = false,
        ),
        GamePreset("zzz-event", ReminderKind.DEADLINE, "Event or Battle Pass ends", "Finish tasks before it closes", verified = true),
        GamePreset("zzz-banner", ReminderKind.CUSTOM_TIMER, "Banner ends", "Last chance to pull a character", verified = true),
    ),
)
