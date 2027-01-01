// Lets the in-progress create form survive rotation and process death through rememberSaveable.
package com.gamenotif.app.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import com.gamenotif.core.TaskType

val TaskFormSaver: Saver<TaskForm, Any> = listSaver(
    save = {
        listOf(
            it.name, it.game, it.type.key, it.resetTime, it.resetZone, it.cooldownHours, it.cooldownMinutes,
            it.deadlineDate, it.deadlineTime, it.rechargeCap, it.rechargeSecondsPerUnit, it.rechargeCurrent,
            it.rechargeTarget, ArrayList(it.preAlertMinutes),
        )
    },
    restore = {
        TaskForm(
            name = it[0] as String,
            game = it[1] as String,
            type = TaskType.fromKey(it[2] as String),
            resetTime = it[3] as String,
            resetZone = it[4] as String,
            cooldownHours = it[5] as String,
            cooldownMinutes = it[6] as String,
            deadlineDate = it[7] as String,
            deadlineTime = it[8] as String,
            rechargeCap = it[9] as String,
            rechargeSecondsPerUnit = it[10] as String,
            rechargeCurrent = it[11] as String,
            rechargeTarget = it[12] as String,
            preAlertMinutes = (it[13] as List<*>).map { minutes -> minutes as Long },
        )
    },
)
