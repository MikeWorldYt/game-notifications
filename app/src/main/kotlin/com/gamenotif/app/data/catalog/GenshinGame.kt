// Genshin Impact presets and regional servers.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.CooldownFor
import com.gamenotif.app.data.catalog.PresetValues.DeadlineAt
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.Duration

// Etc/GMT ids have the sign inverted: Etc/GMT+5 is UTC-5. Fixed offsets because these servers ignore DST.
private val AMERICA = GameServer("America (UTC-5)", "Etc/GMT+5")
private val EUROPE = GameServer("Europe (UTC+1)", "Etc/GMT-1")
private val ASIA = GameServer("Asia (UTC+8)", "Etc/GMT-8")
private val TW_HK_MO = GameServer("TW, HK, MO (UTC+8)", "Etc/GMT-8")

val GENSHIN_IMPACT = CatalogGame(
    id = "genshin-impact",
    name = "Genshin Impact",
    accent = 0xFF5C6BC0,
    servers = listOf(AMERICA, EUROPE, ASIA, TW_HK_MO),
    presets = listOf(
        GamePreset(
            "genshin-daily", ReminderKind.DAILY_RESET, "Daily commissions", "Reset at 04:00 server time; unconfirmed",
            verified = false, values = ResetAt(SERVER_RESET),
        ),
        GamePreset(
            "genshin-resin", ReminderKind.RECHARGE, "Original Resin", "1 resin every 8 min, cap 200",
            verified = true, values = RechargeTo(cap = 200, secondsPerUnit = 480, targetPercent = 100),
        ),
        GamePreset(
            "genshin-transformer", ReminderKind.COOLDOWN, "Parametric Transformer", "Ready again 6 d 22 h after use",
            verified = false, values = CooldownFor(Duration.ofDays(6).plusHours(22)),
        ),
        GamePreset(
            "genshin-realm", ReminderKind.RECHARGE, "Realm currency", "Max rate 30/h; the cap depends on Trust Rank, edit it",
            verified = false, values = RechargeTo(cap = 2_400, secondsPerUnit = 120, targetPercent = 100),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 server date.
        GamePreset(
            "genshin-weekly", ReminderKind.DEADLINE, "Weekly reset", "Weekly bosses and Trounce rewards reset Mondays 04:00 server time; unconfirmed",
            verified = false,
        ),
        GamePreset("genshin-pass", ReminderKind.DEADLINE, "Battle Pass or event ends", "Finish tasks before it closes", verified = true),
        GamePreset(
            "genshin-abyss", ReminderKind.DEADLINE, "Spiral Abyss reset", "Resets on the 16th at 04:00 server time",
            verified = false, values = DeadlineAt(16, SERVER_RESET),
        ),
        GamePreset(
            "genshin-theater", ReminderKind.DEADLINE, "Imaginarium Theater reset", "Resets on the 1st at 04:00 server time",
            verified = false, values = DeadlineAt(1, SERVER_RESET),
        ),
    ),
)
