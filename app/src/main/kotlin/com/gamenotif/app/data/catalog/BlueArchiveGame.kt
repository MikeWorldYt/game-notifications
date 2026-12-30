// Blue Archive presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.CooldownFor
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.Duration
import java.time.LocalTime

val BLUE_ARCHIVE = CatalogGame(
    id = "blue-archive",
    name = "Blue Archive",
    accent = 0xFF1E88E5,
    presets = listOf(
        GamePreset(
            "ba-daily", ReminderKind.DAILY_RESET, "Daily reset", "Missions and daily rewards reset at 04:00 Japan time",
            verified = false, values = ResetAt(SERVER_RESET, "Asia/Tokyo"),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 Japan date.
        GamePreset(
            "ba-weekly", ReminderKind.DEADLINE, "Weekly reset", "Weekly missions reset Mondays 04:00 Japan time",
            verified = false,
        ),
        GamePreset(
            "ba-cafe", ReminderKind.RECHARGE, "Cafe earnings", "Fills as 100 units, about 3 h from claim; edit to your cafe level",
            verified = false, values = RechargeTo(cap = 100, secondsPerUnit = 108, targetPercent = 100),
        ),
        GamePreset(
            "ba-cafe-visit", ReminderKind.DAILY_RESET, "Cafe second visit", "Second student visit at 16:00 Japan time",
            verified = false, values = ResetAt(LocalTime.of(16, 0), "Asia/Tokyo"),
        ),
        GamePreset(
            "ba-cafe-ticket", ReminderKind.COOLDOWN, "Cafe invitation ticket", "Ready again about 20 h after use; sources conflict",
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "ba-ap", ReminderKind.RECHARGE, "AP", "1 AP every 6 min; set the capacity to your level",
            verified = false, values = RechargeTo(cap = 120, secondsPerUnit = 360, targetPercent = 100),
        ),
        GamePreset("ba-event", ReminderKind.DEADLINE, "Event ends", "Spend event currency before the shop closes", verified = true),
    ),
)
