// Limbus Company presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.LocalTime

val LIMBUS_COMPANY = CatalogGame(
    id = "limbus-company",
    name = "Limbus Company",
    accent = 0xFFC62828,
    presets = listOf(
        GamePreset(
            "limbus-daily", ReminderKind.DAILY_RESET, "Daily missions", "Reset at 06:00 Korea time; from player reports",
            verified = false, values = ResetAt(LocalTime.of(6, 0), "Asia/Seoul"),
        ),
        GamePreset(
            "limbus-enkephalin", ReminderKind.RECHARGE, "Enkephalin", "1 every 6 min; the cap grows with level, edit it",
            verified = false, values = RechargeTo(cap = 200, secondsPerUnit = 360, targetPercent = 100),
        ),
        // No weekly kind exists, so the user picks the date.
        GamePreset(
            "limbus-weekly", ReminderKind.DEADLINE, "Weekly Mirror Dungeon bonus", "3 bonus charges recharge on the weekly reset; unconfirmed",
            verified = false,
        ),
        GamePreset("limbus-event", ReminderKind.DEADLINE, "Event or season ends", "Finish event missions before it closes", verified = true),
        GamePreset("limbus-banner", ReminderKind.CUSTOM_TIMER, "Banner ends", "Last chance to pull an Identity or E.G.O", verified = true),
    ),
)
