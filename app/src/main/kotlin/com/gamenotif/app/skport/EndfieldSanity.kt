// Links Endfield sanity reminders to the catalog preset, so SKPORT values land on the right recharge.
package com.gamenotif.app.skport

import com.gamenotif.app.data.catalog.ARKNIGHTS_ENDFIELD
import com.gamenotif.app.data.catalog.PresetValues
import com.gamenotif.core.Task
import com.gamenotif.core.TaskParams
import java.time.Instant

object EndfieldSanity {
    // Tasks store no preset id, so the preset's recharge rate tells sanity apart from other recharges of the game.
    private val secondsPerUnit: Long by lazy {
        val values = ARKNIGHTS_ENDFIELD.presets.first { it.id == "endfield-sanity" }.values
        (values as PresetValues.RechargeTo).secondsPerUnit
    }

    fun matches(task: Task): Boolean {
        val params = task.params
        return !task.deleted && params is TaskParams.Recharge && params.secondsPerUnit == secondsPerUnit &&
            task.game.trim().equals(ARKNIGHTS_ENDFIELD.name, ignoreCase = true)
    }

    // fullAt pins the partial unit already regenerated; it is trusted only when it agrees with the read value.
    fun valueAt(stamina: SkportApi.Stamina, now: Instant): Instant {
        val fullAt = stamina.fullAt ?: return now
        if (stamina.current >= stamina.max) return now
        val at = Instant.ofEpochSecond(fullAt).minusSeconds((stamina.max - stamina.current) * secondsPerUnit)
        return if (!at.isAfter(now) && at.isAfter(now.minusSeconds(secondsPerUnit))) at else now
    }
}
