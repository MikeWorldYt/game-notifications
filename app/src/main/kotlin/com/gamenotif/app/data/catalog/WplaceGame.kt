// Wplace presets.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.RechargeTo

val WPLACE = CatalogGame(
    id = "wplace",
    name = "Wplace",
    accent = 0xFF43A047,
    presets = listOf(
        GamePreset(
            "wplace-pixels", ReminderKind.RECHARGE, "Pixels", "1 pixel every 30 s, capacity 12,000",
            verified = true, values = RechargeTo(cap = 12_000, secondsPerUnit = 30, targetPercent = 80),
        ),
    ),
)
