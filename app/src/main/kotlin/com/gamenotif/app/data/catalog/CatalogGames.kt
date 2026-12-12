// Per-game presets; anything not confirmed in game is flagged verified = false so the form warns the user.
package com.gamenotif.app.data.catalog

import com.gamenotif.app.data.catalog.PresetValues.CooldownFor
import com.gamenotif.app.data.catalog.PresetValues.DeadlineAt
import com.gamenotif.app.data.catalog.PresetValues.RechargeTo
import com.gamenotif.app.data.catalog.PresetValues.ResetAt
import java.time.Duration
import java.time.LocalTime

private val SERVER_RESET = LocalTime.of(4, 0)

// Etc/GMT ids have the sign inverted: Etc/GMT+5 is UTC-5. Fixed offsets because these servers ignore DST.
private val AMERICA = GameServer("America (UTC-5)", "Etc/GMT+5")
private val EUROPE = GameServer("Europe (UTC+1)", "Etc/GMT-1")
private val ASIA = GameServer("Asia (UTC+8)", "Etc/GMT-8")
private val TW_HK_MO = GameServer("TW, HK, MO (UTC+8)", "Etc/GMT-8")

val BLUE_ARCHIVE = CatalogGame(
    id = "blue-archive",
    name = "Blue Archive",
    accent = 0xFF1E88E5,
    presets = listOf(
        GamePreset(
            "ba-daily", ReminderKind.DAILY_RESET, "Daily reset", "Missions and daily rewards reset at 04:00 Japan time",
            verified = false, values = ResetAt(SERVER_RESET, "Asia/Tokyo"),
        ),
        // No weekly kind exists, so the user picks the Monday 04:00 Japan date.
        GamePreset(
            "ba-weekly", ReminderKind.DEADLINE, "Weekly reset", "Weekly missions reset Mondays 04:00 Japan time",
            verified = false,
        ),
        GamePreset(
            "ba-cafe", ReminderKind.RECHARGE, "Cafe earnings", "Fills as 100 units, about 3 h from claim; edit to your cafe level",
            verified = false, values = RechargeTo(cap = 100, secondsPerUnit = 108, targetPercent = 100),
        ),
        GamePreset(
            "ba-cafe-visit", ReminderKind.DAILY_RESET, "Cafe second visit", "Second student visit at 16:00 Japan time",
            verified = false, values = ResetAt(LocalTime.of(16, 0), "Asia/Tokyo"),
        ),
        GamePreset(
            "ba-cafe-ticket", ReminderKind.COOLDOWN, "Cafe invitation ticket", "Ready again about 20 h after use; sources conflict",
            verified = false, values = CooldownFor(Duration.ofHours(20)),
        ),
        GamePreset(
            "ba-ap", ReminderKind.RECHARGE, "AP", "1 AP every 6 min; set the cap to your level",
            verified = false, values = RechargeTo(cap = 120, secondsPerUnit = 360, targetPercent = 100),
        ),
        GamePreset("ba-event", ReminderKind.DEADLINE, "Event ends", "Spend event currency before the shop closes", verified = true),
    ),
)

val WPLACE = CatalogGame(
    id = "wplace",
    name = "Wplace",
    accent = 0xFF43A047,
    presets = listOf(
        GamePreset(
            "wplace-pixels", ReminderKind.RECHARGE, "Pixels", "1 pixel every 30 s, cap 12,000",
            verified = true, values = RechargeTo(cap = 12_000, secondsPerUnit = 30, targetPercent = 80),
        ),
    ),
)

val GENSHIN_IMPACT = CatalogGame(
    id = "genshin-impact",
    name = "Genshin Impact",
    accent = 0xFF5C6BC0,
    servers = listOf(AMERICA, EUROPE, ASIA, TW_HK_MO),
    presets = listOf(
        GamePreset(
            "genshin-daily", ReminderKind.DAILY_RESET, "Daily commissions", "Reset at 04:00 server time",
            verified = true, values = ResetAt(SERVER_RESET),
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
            "genshin-realm", ReminderKind.RECHARGE, "Realm currency", "Teapot coins at max rate 30/h, cap 2,400",
            verified = false, values = RechargeTo(cap = 2_400, secondsPerUnit = 120, targetPercent = 100),
        ),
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

val UMA_MUSUME = CatalogGame(
    id = "uma-musume",
    name = "Uma Musume",
    accent = 0xFFEC407A,
    presets = listOf(
        GamePreset(
            "uma-daily", ReminderKind.DAILY_RESET, "Daily missions", "Reset at midnight Japan time",
            verified = false, values = ResetAt(LocalTime.MIDNIGHT, "Asia/Tokyo"),
        ),
        GamePreset(
            "uma-tp", ReminderKind.RECHARGE, "Trainer Points (TP)", "1 TP every 10 min, cap 100",
            verified = false, values = RechargeTo(cap = 100, secondsPerUnit = 600, targetPercent = 100),
        ),
        GamePreset(
            "uma-rp", ReminderKind.RECHARGE, "Race Points (RP)", "1 RP every 2 h, cap 5",
            verified = false, values = RechargeTo(cap = 5, secondsPerUnit = 7_200, targetPercent = 100),
        ),
        GamePreset("uma-trials", ReminderKind.DEADLINE, "Team Trials or event ends", "Play your runs before it closes", verified = true),
        GamePreset("uma-banner", ReminderKind.CUSTOM_TIMER, "Banner ends", "Last chance to scout a character", verified = true),
    ),
)

val ARKNIGHTS_ENDFIELD = CatalogGame(
    id = "arknights-endfield",
    name = "Arknights: Endfield",
    accent = 0xFFF9A825,
    servers = listOf(AMERICA, EUROPE, ASIA),
    presets = listOf(
        GamePreset(
            "endfield-daily", ReminderKind.DAILY_RESET, "Daily reset", "Dailies reset at 04:00 server time",
            verified = false, values = ResetAt(SERVER_RESET),
        ),
        GamePreset(
            "endfield-sanity", ReminderKind.RECHARGE, "Sanity", "Regenerates over time, starting cap 135",
            verified = false, values = RechargeTo(cap = 135, secondsPerUnit = 432, targetPercent = 100),
        ),
        GamePreset("endfield-event", ReminderKind.DEADLINE, "Event ends", "Finish event stages before it closes", verified = true),
    ),
)
