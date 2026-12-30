// Uma Musume presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.LocalTime

val UMA_MUSUME = CatalogGame(
    id = "uma-musume",
    name = "Uma Musume",
    accent = 0xFFEC407A,
    presets = listOf(
        GamePreset(
            "uma-daily", ReminderKind.DAILY_RESET, "Daily missions", "Reset at midnight Japan time",
            verified = false, values = ResetAt(LocalTime.MIDNIGHT, "Asia/Tokyo"),
        ),
        GamePreset(
            "uma-tp", ReminderKind.RECHARGE, "Training Points (TP)", "1 TP every 10 min, capacity 100; a career run costs 30",
            verified = false, values = RechargeTo(cap = 100, secondsPerUnit = 600, targetPercent = 100),
        ),
        GamePreset(
            "uma-rp", ReminderKind.RECHARGE, "Team Trials RP", "1 RP every 2 h, capacity 5; each Team Trials race costs 1",
            verified = false, values = RechargeTo(cap = 5, secondsPerUnit = 7_200, targetPercent = 100),
        ),
        GamePreset(
            "uma-legend", ReminderKind.DAILY_RESET, "Legend Race tickets", "3 daily tickets refresh with the daily reset",
            verified = false, values = ResetAt(LocalTime.MIDNIGHT, "Asia/Tokyo"),
        ),
        GamePreset("uma-trials", ReminderKind.DEADLINE, "Team Trials or event ends", "Play your runs before it closes", verified = true),
        GamePreset("uma-banner", ReminderKind.CUSTOM_TIMER, "Banner ends", "Last chance to scout a character", verified = true),
    ),
)
