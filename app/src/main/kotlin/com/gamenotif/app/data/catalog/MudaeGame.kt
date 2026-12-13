// Mudae Discord bot presets; most timers are per-server settings, so values only prefill the form.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.CooldownFor
import java.time.Duration

val MUDAE = CatalogGame(
    id = "mudae",
    name = "Mudae",
    accent = 0xFFFF7043,
    presets = listOf(
        GamePreset(
            "mudae-daily", ReminderKind.COOLDOWN, "$" + "daily", "Daily roll reset, usable every 20 h",
            verified = true, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "mudae-dk", ReminderKind.COOLDOWN, "$" + "dk (daily kakera)", "Kakera bonus every 20 h; unconfirmed",
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "mudae-vote", ReminderKind.COOLDOWN, "$" + "vote", "Vote on top.gg every 12 h for a roll reset; unconfirmed",
            verified = false, values = CooldownFor(Duration.ofHours(12)),
        ),
        GamePreset(
            "mudae-claim", ReminderKind.COOLDOWN, "Claim reset", "Default every 3 h but set per server; check with $" + "tu, edit it; unconfirmed",
            verified = false, values = CooldownFor(Duration.ofHours(3)),
        ),
        GamePreset(
            "mudae-rolls", ReminderKind.COOLDOWN, "Roll reset", "Default 10 rolls refreshed every hour, set per server; unconfirmed",
            verified = false, values = CooldownFor(Duration.ofHours(1)),
        ),
        GamePreset(
            "mudae-rt", ReminderKind.COOLDOWN, "$" + "rt (claim reset)", "Resets your claim timer every 20 h; unconfirmed",
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
    ),
)
