// Mudae Discord bot presets; most timers are per-server settings, so values only prefill the form.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.R
import com.gamenotif.app.data.catalog.PresetValues.CooldownFor
import java.time.Duration

val MUDAE = CatalogGame(
    id = "mudae",
    name = "Mudae",
    accent = 0xFFFF7043,
    presets = listOf(
        GamePreset(
            "mudae-daily", ReminderKind.COOLDOWN, R.string.mudae_daily, R.string.mudae_daily_desc,
            verified = true, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "mudae-dk", ReminderKind.COOLDOWN, R.string.mudae_dk, R.string.mudae_dk_desc,
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "mudae-vote", ReminderKind.COOLDOWN, R.string.mudae_vote, R.string.mudae_vote_desc,
            verified = false, values = CooldownFor(Duration.ofHours(12)),
        ),
        GamePreset(
            "mudae-claim", ReminderKind.COOLDOWN, R.string.mudae_claim, R.string.mudae_claim_desc,
            verified = false, values = CooldownFor(Duration.ofHours(3)),
        ),
        GamePreset(
            "mudae-rolls", ReminderKind.COOLDOWN, R.string.mudae_rolls, R.string.mudae_rolls_desc,
            verified = false, values = CooldownFor(Duration.ofHours(1)),
        ),
        GamePreset(
            "mudae-rt", ReminderKind.COOLDOWN, R.string.mudae_rt, R.string.mudae_rt_desc,
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
    ),
)
