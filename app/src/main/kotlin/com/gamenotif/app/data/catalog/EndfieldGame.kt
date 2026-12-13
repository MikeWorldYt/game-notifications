// Arknights: Endfield presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt

val ARKNIGHTS_ENDFIELD = CatalogGame(
    id = "arknights-endfield",
    name = "Arknights: Endfield",
    accent = 0xFFF9A825,
    presets = listOf(
        // One shared instant for every region: 04:00 UTC+8 is 15:00 UTC-5 and 21:00 UTC+1.
        GamePreset(
            "endfield-daily", ReminderKind.DAILY_RESET, "Daily reset", "Dailies reset at 04:00 UTC+8 (15:00 UTC-5, 21:00 UTC+1); unconfirmed",
            verified = false, values = ResetAt(SERVER_RESET, "Etc/GMT-8"),
        ),
        // No weekly kind exists, so the user picks the Monday date; sources disagree on the America server hour.
        GamePreset(
            "endfield-weekly", ReminderKind.DEADLINE, "Weekly reset", "Weekly activities reset Mondays 04:00; America hour is unconfirmed",
            verified = false,
        ),
        GamePreset(
            "endfield-sanity", ReminderKind.RECHARGE, "Sanity",
            "1 per 7 min 12 s (sources say 6 min too); cap depends on Authority Level, 135 is a starting estimate",
            verified = false, values = RechargeTo(cap = 135, secondsPerUnit = 432, targetPercent = 100),
        ),
        GamePreset("endfield-banner", ReminderKind.CUSTOM_TIMER, "Banner ends", "Last chance to pull on the headhunting banner", verified = true),
        GamePreset("endfield-event", ReminderKind.DEADLINE, "Event ends", "Finish event stages before it closes", verified = true),
    ),
)
