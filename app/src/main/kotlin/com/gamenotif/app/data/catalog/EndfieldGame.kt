// Arknights: Endfield presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt

val ARKNIGHTS_ENDFIELD = CatalogGame(
    id = "arknights-endfield",
    name = "Arknights: Endfield",
    accent = 0xFFF9A825,
    presets = listOf(
        // One shared instant for every region: 04:00 UTC+8 is 15:00 UTC-5 and 21:00 UTC+1.
        GamePreset(
            "endfield-daily", ReminderKind.DAILY_RESET, R.string.preset_daily_reset, R.string.endfield_daily_desc,
            verified = false, values = ResetAt(SERVER_RESET, "Etc/GMT-8"),
        ),
        // No weekly kind exists, so the user picks the Monday date; sources disagree on the America server hour.
        GamePreset(
            "endfield-weekly", ReminderKind.DEADLINE, R.string.preset_weekly_reset, R.string.endfield_weekly_desc,
            verified = false,
        ),
        GamePreset(
            "endfield-sanity", ReminderKind.RECHARGE, R.string.endfield_sanity,
            R.string.endfield_sanity_desc,
            verified = false, values = RechargeTo(cap = 135, secondsPerUnit = 432, targetPercent = 100),
        ),
        GamePreset("endfield-banner", ReminderKind.CUSTOM_TIMER, R.string.preset_banner_ends, R.string.endfield_banner_desc, verified = true),
        GamePreset("endfield-event", ReminderKind.DEADLINE, R.string.preset_event_ends, R.string.endfield_event_desc, verified = true),
    ),
)
