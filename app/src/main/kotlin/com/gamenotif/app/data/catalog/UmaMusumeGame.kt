// Uma Musume presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.LocalTime

val UMA_MUSUME = CatalogGame(
    id = "uma-musume",
    name = "Uma Musume",
    accent = 0xFFEC407A,
    presets = listOf(
        GamePreset(
            "uma-daily", ReminderKind.DAILY_RESET, R.string.preset_daily_missions, R.string.uma_daily_desc,
            verified = false, values = ResetAt(LocalTime.MIDNIGHT, "Asia/Tokyo"),
        ),
        GamePreset(
            "uma-tp", ReminderKind.RECHARGE, R.string.uma_tp, R.string.uma_tp_desc,
            verified = false, values = RechargeTo(cap = 100, secondsPerUnit = 600, targetPercent = 100),
        ),
        GamePreset(
            "uma-rp", ReminderKind.RECHARGE, R.string.uma_rp, R.string.uma_rp_desc,
            verified = false, values = RechargeTo(cap = 5, secondsPerUnit = 7_200, targetPercent = 100),
        ),
        GamePreset(
            "uma-legend", ReminderKind.DAILY_RESET, R.string.uma_legend, R.string.uma_legend_desc,
            verified = false, values = ResetAt(LocalTime.MIDNIGHT, "Asia/Tokyo"),
        ),
        GamePreset("uma-trials", ReminderKind.DEADLINE, R.string.uma_trials, R.string.uma_trials_desc, verified = true),
        GamePreset("uma-banner", ReminderKind.CUSTOM_TIMER, R.string.preset_banner_ends, R.string.uma_banner_desc, verified = true),
    ),
)
