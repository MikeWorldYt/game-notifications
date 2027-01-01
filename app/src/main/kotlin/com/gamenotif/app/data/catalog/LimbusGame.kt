// Limbus Company presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.LocalTime

val LIMBUS_COMPANY = CatalogGame(
    id = "limbus-company",
    name = "Limbus Company",
    accent = 0xFFC62828,
    presets = listOf(
        GamePreset(
            "limbus-daily", ReminderKind.DAILY_RESET, R.string.preset_daily_missions, R.string.limbus_daily_desc,
            verified = false, values = ResetAt(LocalTime.of(6, 0), "Asia/Seoul"),
        ),
        GamePreset(
            "limbus-enkephalin", ReminderKind.RECHARGE, R.string.limbus_enkephalin, R.string.limbus_enkephalin_desc,
            verified = false, values = RechargeTo(cap = 200, secondsPerUnit = 360, targetPercent = 100),
        ),
        // No weekly kind exists, so the user picks the date.
        GamePreset(
            "limbus-weekly", ReminderKind.DEADLINE, R.string.limbus_weekly, R.string.limbus_weekly_desc,
            verified = false,
        ),
        GamePreset("limbus-event", ReminderKind.DEADLINE, R.string.limbus_event, R.string.limbus_event_desc, verified = true),
        GamePreset("limbus-banner", ReminderKind.CUSTOM_TIMER, R.string.preset_banner_ends, R.string.limbus_banner_desc, verified = true),
    ),
)
