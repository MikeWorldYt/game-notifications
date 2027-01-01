// Blue Archive presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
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
            "ba-daily", ReminderKind.DAILY_RESET, R.string.preset_daily_reset, R.string.ba_daily_desc,
            verified = false, values = ResetAt(SERVER_RESET, "Asia/Tokyo"),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 Japan date.
        GamePreset(
            "ba-weekly", ReminderKind.DEADLINE, R.string.preset_weekly_reset, R.string.ba_weekly_desc,
            verified = false,
        ),
        GamePreset(
            "ba-cafe", ReminderKind.RECHARGE, R.string.ba_cafe, R.string.ba_cafe_desc,
            verified = false, values = RechargeTo(cap = 100, secondsPerUnit = 108, targetPercent = 100),
        ),
        GamePreset(
            "ba-cafe-visit", ReminderKind.DAILY_RESET, R.string.ba_cafe_visit, R.string.ba_cafe_visit_desc,
            verified = false, values = ResetAt(LocalTime.of(16, 0), "Asia/Tokyo"),
        ),
        GamePreset(
            "ba-cafe-ticket", ReminderKind.COOLDOWN, R.string.ba_ticket, R.string.ba_ticket_desc,
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "ba-ap", ReminderKind.RECHARGE, R.string.ba_ap, R.string.ba_ap_desc,
            verified = false, values = RechargeTo(cap = 120, secondsPerUnit = 360, targetPercent = 100),
        ),
        GamePreset("ba-event", ReminderKind.DEADLINE, R.string.preset_event_ends, R.string.ba_event_desc, verified = true),
    ),
)
