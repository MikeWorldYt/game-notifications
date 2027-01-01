// Wplace presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo

val WPLACE = CatalogGame(
    id = "wplace",
    name = "Wplace",
    accent = 0xFF43A047,
    presets = listOf(
        GamePreset(
            "wplace-pixels", ReminderKind.RECHARGE, R.string.wplace_pixels, R.string.wplace_pixels_desc,
            verified = true, values = RechargeTo(cap = 12_000, secondsPerUnit = 30, targetPercent = 80),
        ),
    ),
)
