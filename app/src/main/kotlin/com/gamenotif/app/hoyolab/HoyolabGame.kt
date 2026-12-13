// Links the two supported HoYoLAB games to their catalog recharge presets, so matching reminders can be corrected.
package com.gamenotif.app.hoyolab

import com.gamenotif.app.data.catalog.CatalogGame
import com.gamenotif.app.data.catalog.GENSHIN_IMPACT
import com.gamenotif.app.data.catalog.PresetValues
import com.gamenotif.app.data.catalog.ZENLESS_ZONE_ZERO
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams

enum class HoyolabGame(val gameId: Int, private val catalog: CatalogGame, private val presetId: String) {
    GENSHIN(2, GENSHIN_IMPACT, "genshin-resin"),
    ZZZ(8, ZENLESS_ZONE_ZERO, "zzz-battery");

    val label: String get() = catalog.name

    // Tasks store no preset id, so the preset's recharge rate tells resin or battery apart from other recharges of the game.
    private val secondsPerUnit: Long by lazy {
        val values = catalog.presets.first { it.id == presetId }.values
        (values as PresetValues.RechargeTo).secondsPerUnit
    }

    fun matches(task: Task): Boolean {
        val params = task.params
        return !task.deleted && params is TaskParams.Recharge && params.secondsPerUnit == secondsPerUnit &&
            task.game.trim().equals(catalog.name, ignoreCase = true)
    }

    companion object {
        fun of(task: Task): HoyolabGame? = entries.firstOrNull { it.matches(task) }

        fun byGameId(id: Int): HoyolabGame? = entries.firstOrNull { it.gameId == id }
    }
}
